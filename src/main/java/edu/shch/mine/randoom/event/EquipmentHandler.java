package edu.shch.mine.randoom.event;

import edu.shch.mine.randoom.Randoom;
import edu.shch.mine.randoom.util.Utils;
import edu.shch.mine.randoom.weaponry.Railgun;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EquipmentHandler implements Listener {
    @Getter(lazy = true)
    private static final EquipmentHandler instance = new EquipmentHandler();
    public static Map<Player, Railgun> railguns = HashMap.newHashMap(2);
    private static final List<Entity> projectiles = new ArrayList<>();
    public static final String coordRegEx = "\\d+(\\.\\d+)?/\\d+(\\.\\d+)?/\\d+(\\.\\d+)?";

    @EventHandler
    public void handlePearl(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof EnderPearl pearl &&
            pearl.getShooter() instanceof Player player
        ) {
            ItemStack stack = player.getInventory().getItemInOffHand();
            if (stack.getType() == Material.PAPER) {
                Component display = stack.getItemMeta().displayName();
                if (display instanceof TextComponent text) {
                    String coords = text.content();
                    if (coords.matches(coordRegEx)) {
                        int firstSep = coords.indexOf('/');
                        int secondSep = coords.indexOf('/', firstSep + 1);
                        double x = Double.parseDouble(coords.substring(0, firstSep));
                        double y = Double.parseDouble(coords.substring(firstSep + 1, secondSep));
                        double z = Double.parseDouble(coords.substring(secondSep + 1));

                        double cx = player.getX();
                        double cy = player.getY();
                        double cz = player.getZ();
                        System.out.printf("Pre: %f | %f | %f%n", cx, cy, cz);

                        player.setVelocity(new Vector(x, y, 0));

                        Bukkit.getScheduler().runTaskLater(Randoom.getInstance(), () -> {
                            System.out.printf("Post: %f | %f | %f%n",
                                player.getX(),
                                player.getY(),
                                player.getZ());
                        }, (int) ((y + 1) * 20));

                        event.setCancelled(true);
                        pearl.remove();
                        // double a = -9.81;
                    }
                }
            }
        }
    }

    @EventHandler
    public void handle(EntityShootBowEvent event) {
        if (event.getHand() == EquipmentSlot.HAND &&
            Railgun.isRailgun(event.getBow()) &&
            event.getEntity() instanceof Player player
        ) {
            Railgun gun = createRailgun(player);
            projectiles.add(event.getProjectile());
            gun.startShoot(event.getProjectile());

            Bukkit.getScheduler().runTaskLater(Randoom.getInstance(), () -> {
                if (projectiles.remove(event.getProjectile())) {
                    gun.endShoot(player.getEyeLocation(), event.getProjectile().getLocation(), false);
                    event.getProjectile().remove();
                }
            }, 3);
        }
    }

    private static @NonNull Railgun createRailgun(Player player) {
        return railguns.computeIfAbsent(player, Railgun::new);
    }

    @EventHandler
    public void onHit(ProjectileHitEvent event) {
        if (projectiles.remove(event.getEntity())) {
            Player player = (Player) Objects.requireNonNull(event.getEntity().getShooter());
            Railgun gun = createRailgun(player);
            if (event.getHitEntity() != null) {
                gun.endShoot(player.getEyeLocation(), event.getHitEntity().getLocation(), true);
            } else if (event.getHitBlock() != null) {
                gun.endShoot(player.getEyeLocation(), event.getHitBlock().getLocation(), true);
            }
        }
    }

    @EventHandler
    public void give(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        sendTexturePack(player);
        createRailgun(player);
        var potentialGuns = player.getInventory().all(Railgun.vanilla);
        if (potentialGuns.values().stream().noneMatch(Railgun::isRailgun)) {
            player.give(Railgun.getItem());
        }
    }

    private static void sendTexturePack(Player player) {
        try {
            int port = Randoom.getRandom().nextInt(1 << 10, 1 << 16);
            Utils.serveResources(port, player);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Randoom.getInstance().getLogger()
                .severe("Couldn't send Texture Pack to %s".formatted(player.getName()));
        }
    }
}

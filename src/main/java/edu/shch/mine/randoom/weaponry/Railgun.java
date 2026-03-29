package edu.shch.mine.randoom.weaponry;

import edu.shch.mine.randoom.Randoom;
import lombok.AllArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@AllArgsConstructor
public class Railgun {
    public Player owner;

    public static final Material vanilla = Material.CROSSBOW;

    public void startShoot(@NotNull Entity projectile) {
        var inventory = owner.getInventory();
        if (isRailgun(inventory.getItemInMainHand())) {
            var velocity = projectile.getVelocity();
            projectile.setInvisible(true);
            projectile.setVelocity(velocity.clone().multiply(128));
        }
    }

    public void endShoot(@NotNull Location origin, @NotNull Location target, boolean hit) {
        var direction = target.clone().subtract(origin.clone()).toVector();
        var steps = Math.max(1, Math.floor(direction.length()));
        var step = direction.normalize();
        for (int i = 0; i < steps; i++) {
            Particle.SCULK_CHARGE_POP.builder()
                .location(origin)
                .offset(step.getX(), step.getY(), step.getZ())
                .count(0)
                .extra(1)
                .spawn();
            origin.add(step);
        }

        if (hit) {
            Particle.EXPLOSION.builder()
                .location(target)
                .offset(-2., 0, 0)
                .count(2)
                .spawn();
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    public static boolean isRailgun(ItemStack item) {
        if (item != null && item.getType().equals(vanilla)) {
            var meta = item.getItemMeta();
            var model = meta.getCustomModelDataComponent();
            return model.getStrings().contains("railgun");
        }
        return false;
    }

    @SuppressWarnings("UnstableApiUsage")
    public static ItemStack getItem() {
        var item = new ItemStack(vanilla);
        var meta = item.getItemMeta();
        var model = meta.getCustomModelDataComponent();
        model.setStrings(List.of("railgun"));
        meta.setCustomModelDataComponent(model);
        item.setItemMeta(meta);
        return item;
    }
}

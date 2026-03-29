package edu.shch.mine.randoom;

import edu.shch.mine.randoom.event.EquipmentHandler;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

@SuppressWarnings("unused")
public final class Randoom extends JavaPlugin {
    @Getter
    private static Randoom instance;
    @Getter
    private static final Random random = new Random(42L);

    @Override
    public void onEnable() {
        instance = this;

        Bukkit.getPluginManager().registerEvents(EquipmentHandler.getInstance(), this);

        getLogger().info("Randoom Loaded.");
    }
}

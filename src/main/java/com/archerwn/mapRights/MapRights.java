package com.archerwn.mapRights;

import com.archerwn.mapRights.commands.MapRightsCommand;
import com.archerwn.mapRights.commands.MapRightsCommandCompleter;
import com.archerwn.mapRights.hooks.PAPIMapRightsHook;
import com.archerwn.mapRights.listeners.MapCopyListener_v1_21;
import com.archerwn.mapRights.manager.ConfigManager;
import com.archerwn.mapRights.manager.EconomyManager;
import com.archerwn.mapRights.manager.LangManager;
import com.archerwn.mapRights.manager.ServerCompatibility;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class MapRights extends JavaPlugin {

    private static MapRights instance;

    private static Economy economy;

    private PAPIMapRightsHook papiHook;

    public static MapRights getInstance() {
        return instance;
    }

    public static Economy getEconomy() {
        return economy;
    }

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        ServerCompatibility.log(this);

        // Setup managers
        ConfigManager.getInstance().setup(this);
        LangManager.getInstance().setup(this, ConfigManager.getInstance().getConfig().getString("language"));
        EconomyManager.getInstance().setup(this, ConfigManager.getInstance().getConfig().getBoolean("economy.enable"));

        // Hook [PlaceholderAPI]
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null &&
            Objects.requireNonNull(getServer().getPluginManager().getPlugin("PlaceholderAPI")).isEnabled()) {
            papiHook = new PAPIMapRightsHook(this);
            boolean success = papiHook.register();
            if (success) {
                getLogger().info("PlaceholderAPI hook has been enabled!");
            } else {
                getLogger().warning("PlaceholderAPI hook has failed to enable!");
            }
        }

        // Register commands
        Objects.requireNonNull(getCommand("maprights")).setExecutor(new MapRightsCommand());
        Objects.requireNonNull(getCommand("maprights")).setTabCompleter(new MapRightsCommandCompleter());

        // Register listeners.
        //
        // MapCopyListener_v1_21 extends MapCopyListener, so registering it also
        // registers the inherited InventoryClickEvent handler (cartography table)
        // alongside its own CrafterCraftEvent handler (crafter block). The crafter
        // and CrafterCraftEvent have existed since Minecraft 1.21, so this listener
        // is always the correct choice on 1.21+ / 26.x servers. The previous
        // "1.x" version-string parsing broke on the 26.2 version scheme and
        // disabled the whole plugin, so it has been removed.
        getServer().getPluginManager().registerEvents(new MapCopyListener_v1_21(), this);

        getLogger().info("MapRights has been enabled!");
    }

    @Override
    public void onDisable() {
        if (papiHook != null && papiHook.isRegistered()) {
            papiHook.unregister();
            papiHook = null;
        }
        getLogger().info("MapRights has been disabled!");
    }
}


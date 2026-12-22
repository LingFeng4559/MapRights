package com.archerwn.mapRights.manager;

import org.bukkit.Server;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Reports the server API line without coupling the plugin to a CraftBukkit
 * package name or a particular fork name. No feature is disabled based on the
 * reported string; the plugin uses the public Folia/Bukkit API shared by 26.2,
 * 26.3, 26.4 and 26.4.1. The 26.4 prefix also covers its patch releases.
 */
public final class ServerCompatibility {

    private ServerCompatibility() {
    }

    public static void log(JavaPlugin plugin) {
        Server server = plugin.getServer();
        String minecraftVersion = server.getMinecraftVersion();
        String serverName = server.getName();
        String bukkitVersion = server.getBukkitVersion();

        if (minecraftVersion.startsWith("26.2")
                || minecraftVersion.startsWith("26.3")
                || minecraftVersion.startsWith("26.4")) {
            plugin.getLogger().info("Detected " + serverName + " " + minecraftVersion
                    + " (" + bukkitVersion + "); using the shared public Folia API path.");
            return;
        }

        plugin.getLogger().warning("Detected " + serverName + " " + minecraftVersion
                + " (" + bukkitVersion + "). No version-specific NMS path is enabled;"
                + " MapRights targets Minecraft 26.2, 26.3, 26.4 and 26.4.1.");
    }
}

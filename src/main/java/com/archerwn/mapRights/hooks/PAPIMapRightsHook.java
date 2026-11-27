package com.archerwn.mapRights.hooks;

import com.archerwn.mapRights.manager.ConfigManager;
import com.archerwn.mapRights.manager.MapManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class PAPIMapRightsHook extends PlaceholderExpansion {

    private JavaPlugin plugin;

    private final ConfigManager configManager = ConfigManager.getInstance();

    private final MapManager mapManager = MapManager.getInstance();

    public PAPIMapRightsHook(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return plugin.getName().toLowerCase();
    }

    @Override
    @NotNull
    public String getAuthor() {
        return plugin.getDescription().getAuthors().getFirst();
    }

    @Override
    @NotNull
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean canRegister() {
        return (plugin.getServer().getPluginManager().getPlugin("MapRights") != null);
    }

    @Override
    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("author")) {
            ItemStack itemStack = heldMap(player);
            if (itemStack == null) {
                return null;
            }

            return mapManager.getAuthor(itemStack);
        }

        if (params.equalsIgnoreCase("sign_cost")) {
            return configManager.getConfig().getDouble("economy.sign-cost") + "";
        }

        if (params.equalsIgnoreCase("unsign_cost")) {
            return configManager.getConfig().getDouble("economy.unsign-cost") + "";
        }

        if (params.startsWith("info")) {
            String arg = params.length() > 5 ? params.substring(5) : "";

            ItemStack itemStack = heldMap(player);
            if (itemStack == null) {
                return null;
            }
            Map<String, String> info = mapManager.getInfo(itemStack);

            return switch (arg) {
                case "sign_time" -> info.getOrDefault("signTime", null);
                case "sign_world" -> info.getOrDefault("signWorld", null);
                case "sign_location" -> info.getOrDefault("signLocation", null);
                case "map_world" -> info.getOrDefault("mapWorld", null);
                case "map_location" -> info.getOrDefault("mapLocation", null);
                default -> null;
            };
        }

        return null;
    }

    /**
     * Returns the filled map the player is holding, or {@code null} if there is
     * none. On Folia a placeholder request may be resolved off the thread that
     * owns the player (e.g. an async scoreboard task), where touching live
     * entity state throws; in that case we simply report no map rather than
     * letting the exception bubble up into the requesting plugin.
     */
    @Nullable
    private ItemStack heldMap(@Nullable Player player) {
        try {
            if (player == null || !Bukkit.isOwnedByCurrentRegion(player) || !player.isOnline()) {
                return null;
            }

            ItemStack itemStack = player.getInventory().getItemInMainHand();
            return mapManager.isFilledMap(itemStack) ? itemStack : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}


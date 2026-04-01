/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.tools;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Hex {
    private static final Pattern hexPattern1 = Pattern.compile("&#([a-fA-F0-9]{6})", 2);
    private static final Pattern hexPattern2 = Pattern.compile("&x([&a-fA-F0-9]){12}", 2);
    private static final Pattern hexPattern3 = Pattern.compile("<#([a-fA-F0-9]{6})>", 2);

    @NotNull
    public static String hex(@NotNull String message) {
        message = Hex.replaceHexFormat(message, hexPattern1, "&#");
        message = Hex.replaceHexFormat(message, hexPattern2, "&x");
        message = Hex.replaceHexFormat(message, hexPattern3, "<#");
        return net.md_5.bungee.api.ChatColor.translateAlternateColorCodes((char)'&', (String)message);
    }

    private static String replaceHexFormat(String message, Pattern pattern, String formatPrefix) {
        Matcher matcher = pattern.matcher(message);
        while (matcher.find()) {
            String hexColor = matcher.group();
            String normalizedColor = Hex.normalizeHexColor(hexColor, formatPrefix);
            message = message.replace(hexColor, net.md_5.bungee.api.ChatColor.of((String)normalizedColor).toString());
        }
        return message;
    }

    private static String normalizeHexColor(String hexColor, String formatPrefix) {
        if (formatPrefix.equals("&#") || formatPrefix.equals("<#")) {
            hexColor = hexColor.substring(2, 8);
            return "#" + hexColor;
        }
        if (formatPrefix.equals("&x")) {
            StringBuilder normalized = new StringBuilder("#");
            for (int i = 2; i < hexColor.length(); i += 2) {
                char colorChar = hexColor.charAt(i + 1);
                if (!Character.isDigit(colorChar) && (colorChar < 'a' || colorChar > 'f') && (colorChar < 'A' || colorChar > 'F')) continue;
                normalized.append(colorChar);
            }
            return normalized.toString();
        }
        return hexColor;
    }

    @NotNull
    public static String setPlaceholders(@Nullable OfflinePlayer player, @NotNull String string) {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                return PlaceholderAPI.setPlaceholders((OfflinePlayer)player, (String)string);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        return string;
    }

    @NotNull
    public static String setPlaceholders(@NotNull String string) {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                return PlaceholderAPI.setPlaceholders(null, (String)string);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        return string;
    }

    public static String color(String string) {
        return ChatColor.translateAlternateColorCodes((char)'&', (String)string);
    }
}

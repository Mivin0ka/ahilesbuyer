/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.tools;

import lombok.Generated;
import org.bukkit.Bukkit;

public final class Logger {
    private static final java.util.logging.Logger logger = Bukkit.getLogger();

    public static void warn(String message) {
        logger.warning("\u00a77[\u00a7eAhilesBuyer\u00a77] \u00a76WARN \u00a7e" + message);
    }

    public static void info(String message) {
        logger.info("\u00a77[\u00a7aAhilesBuyer\u00a77] \u00a7aINFO \u00a7f" + message);
    }

    public static void success(String message) {
        logger.info("\u00a77[\u00a7aAhilesBuyer\u00a77] \u00a7aINFO \u00a7a" + message);
    }

    public static void error(String message) {
        logger.warning("\u00a77[\u00a7cAhilesBuyer\u00a77] \u00a74ERROR \u00a7c" + message);
    }

    @Generated
    private Logger() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

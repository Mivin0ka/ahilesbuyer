/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.functions;

public class Boost {
    private final String name;
    private final String permission;
    private final double coefficient;

    public Boost(String name, String permission, double coefficient) {
        this.name = name;
        this.permission = permission;
        this.coefficient = coefficient;
    }

    public String name() {
        return name;
    }

    public String permission() {
        return permission;
    }

    public double coefficient() {
        return coefficient;
    }
}

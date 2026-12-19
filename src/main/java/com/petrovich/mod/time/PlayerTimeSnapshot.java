package com.petrovich.mod.time;

public class PlayerTimeSnapshot {
    public final double x;
    public final double y;
    public final double z;
    public final float yaw;
    public final float pitch;
    public final float health;
    public final int foodLevel;
    public final float saturation;
    public final double motionX;
    public final double motionY;
    public final double motionZ;

    public PlayerTimeSnapshot(double x, double y, double z, float yaw, float pitch,
                              float health, int foodLevel, float saturation,
                              double motionX, double motionY, double motionZ) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.health = health;
        this.foodLevel = foodLevel;
        this.saturation = saturation;
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
    }
}

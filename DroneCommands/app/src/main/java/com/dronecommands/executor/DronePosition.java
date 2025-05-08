package com.dronecommands.executor;

public class DronePosition {
    private final double posX;
    private final double posY;
    private final double posZ;

    public DronePosition(double posX, double posY, double posZ) {
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public double getPosX() {
        return posX;
    }

    public double getPosY() {
        return posY;
    }

    public double getPosZ() {
        return posZ;
    }

}

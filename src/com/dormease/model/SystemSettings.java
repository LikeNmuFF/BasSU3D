package com.dormease.model;

/**
 * Configurable default utility charges and late-fee policy.
 */
public class SystemSettings {
    private double defaultElectricityFee;
    private double defaultWaterFee;
    private int gracePeriodDays;
    private double dailyLateFee;

    public SystemSettings(double defaultElectricityFee, double defaultWaterFee,
                          int gracePeriodDays, double dailyLateFee) {
        this.defaultElectricityFee = defaultElectricityFee;
        this.defaultWaterFee = defaultWaterFee;
        this.gracePeriodDays = gracePeriodDays;
        this.dailyLateFee = dailyLateFee;
    }

    public static SystemSettings defaults() {
        return new SystemSettings(500.0, 200.0, 5, 50.0);
    }

    public double getDefaultElectricityFee() { return defaultElectricityFee; }
    public void setDefaultElectricityFee(double defaultElectricityFee) {
        this.defaultElectricityFee = defaultElectricityFee;
    }

    public double getDefaultWaterFee() { return defaultWaterFee; }
    public void setDefaultWaterFee(double defaultWaterFee) {
        this.defaultWaterFee = defaultWaterFee;
    }

    public int getGracePeriodDays() { return gracePeriodDays; }
    public void setGracePeriodDays(int gracePeriodDays) {
        this.gracePeriodDays = gracePeriodDays;
    }

    public double getDailyLateFee() { return dailyLateFee; }
    public void setDailyLateFee(double dailyLateFee) {
        this.dailyLateFee = dailyLateFee;
    }
}

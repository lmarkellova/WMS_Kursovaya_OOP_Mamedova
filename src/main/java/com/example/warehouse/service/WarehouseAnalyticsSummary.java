package com.example.warehouse.service;

public class WarehouseAnalyticsSummary {
    private final int totalWarehouses;
    private final int totalCapacity;
    private final int currentTotal;
    private final double utilizationPercent;
    private final int dataPoints;
    private final Double slopePerDay;
    private final Double intercept;
    private final Double r2;
    private final Long daysToFull;
    private final boolean sufficientData;

    public WarehouseAnalyticsSummary(int totalWarehouses,
                                     int totalCapacity,
                                     int currentTotal,
                                     double utilizationPercent,
                                     int dataPoints,
                                     Double slopePerDay,
                                     Double intercept,
                                     Double r2,
                                     Long daysToFull,
                                     boolean sufficientData) {
        this.totalWarehouses = totalWarehouses;
        this.totalCapacity = totalCapacity;
        this.currentTotal = currentTotal;
        this.utilizationPercent = utilizationPercent;
        this.dataPoints = dataPoints;
        this.slopePerDay = slopePerDay;
        this.intercept = intercept;
        this.r2 = r2;
        this.daysToFull = daysToFull;
        this.sufficientData = sufficientData;
    }

    public int getTotalWarehouses() {
        return totalWarehouses;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public int getCurrentTotal() {
        return currentTotal;
    }

    public double getUtilizationPercent() {
        return utilizationPercent;
    }

    public int getDataPoints() {
        return dataPoints;
    }

    public Double getSlopePerDay() {
        return slopePerDay;
    }

    public Double getIntercept() {
        return intercept;
    }

    public Double getR2() {
        return r2;
    }

    public Long getDaysToFull() {
        return daysToFull;
    }

    public boolean isSufficientData() {
        return sufficientData;
    }
}

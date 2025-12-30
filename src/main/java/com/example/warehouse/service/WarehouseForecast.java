package com.example.warehouse.service;

public class WarehouseForecast {
    private final int currentTotal;
    private final int dataPoints;
    private final Double slopePerDay;
    private final Double r2;
    private final Long daysToFull;
    private final boolean sufficientData;

    public WarehouseForecast(int currentTotal,
                             int dataPoints,
                             Double slopePerDay,
                             Double r2,
                             Long daysToFull,
                             boolean sufficientData) {
        this.currentTotal = currentTotal;
        this.dataPoints = dataPoints;
        this.slopePerDay = slopePerDay;
        this.r2 = r2;
        this.daysToFull = daysToFull;
        this.sufficientData = sufficientData;
    }

    public int getCurrentTotal() {
        return currentTotal;
    }

    public int getDataPoints() {
        return dataPoints;
    }

    public Double getSlopePerDay() {
        return slopePerDay;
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

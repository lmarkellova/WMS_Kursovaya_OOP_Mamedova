package com.example.warehouse.service;

import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.entity.WarehouseSnapshot;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.WarehouseSnapshotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

@Service
public class WarehouseForecastService {
    private static final int WINDOW_HOURS = 24;
    private static final int WINDOW_POINTS = 120;
    private static final int MIN_POINTS = 2;

    @Autowired
    private WarehouseSnapshotRepository snapshotRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private WarehouseSnapshotService snapshotService;

    public Map<String, WarehouseForecast> buildForecasts(List<Warehouse> warehouses) { //прогноз по каждому складу
        snapshotService.captureSnapshots(warehouses, LocalDateTime.now());
        Map<String, WarehouseForecast> forecasts = new HashMap<>();
        for (Warehouse warehouse : warehouses) {
            forecasts.put(warehouse.getId(), buildForecast(warehouse));
        }
        return forecasts;
    }

    public WarehouseAnalyticsSummary buildOverallSummary(List<Warehouse> warehouses) { //общая сводка по складам
        snapshotService.captureSnapshots(warehouses, LocalDateTime.now());

        int totalWarehouses = warehouses.size();
        int totalCapacity = warehouses.stream()
                .map(Warehouse::getCapacity)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        int currentTotal = safeTotalAll();
        double utilizationPercent = totalCapacity > 0
                ? (currentTotal * 100.0) / totalCapacity
                : 0.0;

        LocalDateTime endTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime startTime = endTime.minusHours(WINDOW_HOURS);
        List<WarehouseSnapshot> snapshots = snapshotRepository.findBySnapshotTimeBetween(startTime, endTime);
        TreeMap<LocalDateTime, Integer> totalsByTime = new TreeMap<>();
        for (WarehouseSnapshot snapshot : snapshots) {
            totalsByTime.merge(snapshot.getSnapshotTime(), snapshot.getTotalQuantity(), Integer::sum);
        }

        if (totalsByTime.size() < MIN_POINTS) {
            return new WarehouseAnalyticsSummary(
                    totalWarehouses,
                    totalCapacity,
                    currentTotal,
                    utilizationPercent,
                    totalsByTime.size(),
                    null,
                    null,
                    null,
                    null,
                    false
            );
        }

        RegressionResult regression = calculateRegressionFromTotals(totalsByTime);
        if (!regression.valid) {
            return new WarehouseAnalyticsSummary(
                    totalWarehouses,
                    totalCapacity,
                    currentTotal,
                    utilizationPercent,
                    totalsByTime.size(),
                    null,
                    null,
                    null,
                    null,
                    false
            );
        }

        Long daysToFull = null;
        if (totalCapacity > 0 && regression.slope > 0) {
            double remaining = totalCapacity - currentTotal;
            if (remaining <= 0) {
                daysToFull = 0L;
            } else {
                daysToFull = (long) Math.ceil(remaining / regression.slope);
            }
        }

        return new WarehouseAnalyticsSummary(
                totalWarehouses,
                totalCapacity,
                currentTotal,
                utilizationPercent,
                totalsByTime.size(),
                regression.slope,
                regression.intercept,
                regression.r2,
                daysToFull,
                true
        );
    }

    private WarehouseForecast buildForecast(Warehouse warehouse) {
        List<WarehouseSnapshot> snapshots = snapshotRepository
                .findByWarehouse_IdOrderBySnapshotTimeDesc(
                        warehouse.getId(),
                        PageRequest.of(0, WINDOW_POINTS)
                );
        if (snapshots.isEmpty()) {
            int currentTotal = safeTotal(warehouse.getId());
            return new WarehouseForecast(currentTotal, 0, null, null, null, false);
        }

        Collections.reverse(snapshots);
        int currentTotal = snapshots.get(snapshots.size() - 1).getTotalQuantity();
        if (snapshots.size() < MIN_POINTS) {
            return new WarehouseForecast(currentTotal, snapshots.size(), null, null, null, false);
        }

        RegressionResult regression = calculateRegression(snapshots);
        if (!regression.valid) {
            return new WarehouseForecast(currentTotal, snapshots.size(), null, null, null, false);
        }

        Long daysToFull = null;
        Integer capacity = warehouse.getCapacity();
        if (capacity != null && regression.slope > 0) {
            double remaining = capacity - currentTotal;
            if (remaining <= 0) {
                daysToFull = 0L;
            } else {
                daysToFull = (long) Math.ceil(remaining / regression.slope);
            }
        }

        return new WarehouseForecast(
                currentTotal,
                snapshots.size(),
                regression.slope,
                regression.r2,
                daysToFull,
                true
        );
    }

    private int safeTotal(String warehouseId) {
        Long total = inventoryRepository.sumQuantityByWarehouseId(warehouseId);
        return total == null ? 0 : Math.toIntExact(total);
    }

    private int safeTotalAll() {
        Long total = inventoryRepository.sumQuantityAll();
        return total == null ? 0 : Math.toIntExact(total);
    }

    private RegressionResult calculateRegression(List<WarehouseSnapshot> snapshots) {
        int n = snapshots.size();
        LocalDateTime baseTime = snapshots.get(0).getSnapshotTime();

        double sumX = 0;
        double sumY = 0;
        double sumXX = 0;
        double sumXY = 0;

        for (WarehouseSnapshot snapshot : snapshots) {
            double x = Duration.between(baseTime, snapshot.getSnapshotTime()).toMinutes() / 1440.0;
            double y = snapshot.getTotalQuantity();
            sumX += x;
            sumY += y;
            sumXX += x * x;
            sumXY += x * y;
        }

        double denom = n * sumXX - sumX * sumX;
        if (denom == 0) {
            return RegressionResult.invalid();
        }

        double slope = (n * sumXY - sumX * sumY) / denom;
        double intercept = (sumY - slope * sumX) / n;

        double meanY = sumY / n;
        double ssTot = 0;
        double ssRes = 0;
        for (WarehouseSnapshot snapshot : snapshots) {
            double x = Duration.between(baseTime, snapshot.getSnapshotTime()).toMinutes() / 1440.0;
            double y = snapshot.getTotalQuantity();
            double yHat = intercept + slope * x;
            ssTot += Math.pow(y - meanY, 2);
            ssRes += Math.pow(y - yHat, 2);
        }

        double r2 = ssTot == 0 ? 1.0 : 1.0 - (ssRes / ssTot);
        return new RegressionResult(slope, intercept, r2, true);
    }

    private RegressionResult calculateRegressionFromTotals(TreeMap<LocalDateTime, Integer> totalsByTime) {
        int n = totalsByTime.size();
        LocalDateTime baseTime = totalsByTime.firstKey();

        double sumX = 0;
        double sumY = 0;
        double sumXX = 0;
        double sumXY = 0;

        for (Map.Entry<LocalDateTime, Integer> entry : totalsByTime.entrySet()) {
            double x = Duration.between(baseTime, entry.getKey()).toMinutes() / 1440.0;
            double y = entry.getValue();
            sumX += x;
            sumY += y;
            sumXX += x * x;
            sumXY += x * y;
        }

        double denom = n * sumXX - sumX * sumX;
        if (denom == 0) {
            return RegressionResult.invalid();
        }

        double slope = (n * sumXY - sumX * sumY) / denom;
        double intercept = (sumY - slope * sumX) / n;

        double meanY = sumY / n;
        double ssTot = 0;
        double ssRes = 0;
        for (Map.Entry<LocalDateTime, Integer> entry : totalsByTime.entrySet()) {
            double x = Duration.between(baseTime, entry.getKey()).toMinutes() / 1440.0;
            double y = entry.getValue();
            double yHat = intercept + slope * x;
            ssTot += Math.pow(y - meanY, 2);
            ssRes += Math.pow(y - yHat, 2);
        }

        double r2 = ssTot == 0 ? 1.0 : 1.0 - (ssRes / ssTot);
        return new RegressionResult(slope, intercept, r2, true);
    }

    private static class RegressionResult {
        private final double slope;
        private final double intercept;
        private final double r2;
        private final boolean valid;

        private RegressionResult(double slope, double intercept, double r2, boolean valid) {
            this.slope = slope;
            this.intercept = intercept;
            this.r2 = r2;
            this.valid = valid;
        }

        private static RegressionResult invalid() {
            return new RegressionResult(0, 0, 0, false);
        }
    }
}

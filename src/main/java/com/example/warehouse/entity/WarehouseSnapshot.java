package com.example.warehouse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse_snapshots", uniqueConstraints = { //сколько товаров на складе всего, сколько разных видов (и для какого склада)
        @UniqueConstraint(columnNames = {"warehouse_id", "snapshot_time"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "snapshot_id")
    private String id;

    @Column(name = "snapshot_time", nullable = false)
    private LocalDateTime snapshotTime;

    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    @Column(name = "item_count", nullable = false)
    private Integer itemCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouse_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Warehouse warehouse;
}

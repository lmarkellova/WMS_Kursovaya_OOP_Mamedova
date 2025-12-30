//МОДЕЛЬНЫЙ СЛОЙ ENTITY
package com.example.warehouse.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity //сопоставление с таблицей бд
@Table(name = "inventory") //название
@Data //Lombok - геттеры, сеттеры, toString, HashCode и др
@NoArgsConstructor //конструктор без аргументов
@AllArgsConstructor //конструктор с параметрами
@Builder //паттерн для создания объектов
public class Inventory {
    @Id //первичный ключ
    @GeneratedValue(strategy = GenerationType.UUID) // ID - случайно генерируется UUID

    @Column(name = "inventory_id") // Сопоставление с колонками таблицы
    private String id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Product product;
    @Column(name = "quantity")
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY) //связь многие(товары) к одному(складу), загрузка при обращении
    @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouse_id") //связь по внешнему ключу
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnoreProperties("inventories") //игнорируем товары в списке складов
    private Warehouse warehouse;
    }

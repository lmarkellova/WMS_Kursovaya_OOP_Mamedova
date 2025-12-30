//МОДЕЛЬНЫЙ СЛОЙ WAREHOUSE
package com.example.warehouse.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity //сопоставление с таблицей бд
@Table(name = "warehouses") //название
@JsonIgnoreProperties({"inventoryList"}) //игнорирует поле inventorylist в JSON
@Data // Lombok: геттеры, сеттеры, toString, equals, hashCode
@NoArgsConstructor // конструктор без параметров
@AllArgsConstructor // конструктор со всеми параметрами
@Builder // паттерн Builder для создания объектов
public class Warehouse {
    @Id //первичный ключ
    @GeneratedValue(strategy = GenerationType.UUID) //генерируется случайный UUID

    @Column(name = "warehouse_id") // Сопоставление колонкам таблицы
    private String id;
    @Column(name = "location")
    private String location;
    @Column(name = "capacity")
    private Integer capacity;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, fetch = FetchType.LAZY) //Связь один ко многим
    @ToString.Exclude // исключаем inventoryList из toString, equals и hashCode
                      // чтобы избежать циклических ссылок
    @EqualsAndHashCode.Exclude
    private List<Inventory> inventoryList = new ArrayList<>(); //список товаров склада

    @Transient
    public int getCurrentStockLevel() {
        if (inventoryList == null) {
            return 0;
        }
        return inventoryList.stream()
                .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                .sum();
    }
}

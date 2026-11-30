package ma.enset.inventory.query.entity;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.inventory.coreapi.InventoryApi.ProductStatus;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;
    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;
}

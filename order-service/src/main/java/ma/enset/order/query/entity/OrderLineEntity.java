package ma.enset.order.query.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_lines")
@Getter
@Setter
@NoArgsConstructor
public class OrderLineEntity {
    @Id
    private String id;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double discount;
    @ManyToOne
    private Order order;
}

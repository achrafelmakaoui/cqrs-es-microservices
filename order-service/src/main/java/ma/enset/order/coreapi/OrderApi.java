package ma.enset.order.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Core API of the Order bounded context. */
public final class OrderApi {
    private OrderApi() {}

    /** Créée, Activée, Abandonnée, En préparation, Expédiée, Livrée. */
    public enum OrderStatus {
        CREATED, ACTIVATED, CANCELLED, IN_PREPARATION, SHIPPED, DELIVERED;

        private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
                CREATED, Set.of(ACTIVATED, CANCELLED),
                ACTIVATED, Set.of(IN_PREPARATION, CANCELLED),
                IN_PREPARATION, Set.of(SHIPPED, CANCELLED),
                SHIPPED, Set.of(DELIVERED),
                DELIVERED, Set.of(),
                CANCELLED, Set.of());

        public boolean canMoveTo(OrderStatus next) {
            return TRANSITIONS.get(this).contains(next);
        }
    }

    // ---------- Value object ----------
    /** discount is a percentage (0 - 100). */
    public record OrderLine(String id, String productId, String productName, int quantity, double unitPrice,
                            double discount) {
        public double amount() {
            return quantity * unitPrice * (1 - discount / 100.0);
        }
    }

    // ---------- REST inputs ----------
    public record OrderLineRequest(String productId, String productName, int quantity, double unitPrice,
                                   double discount) {}

    public record OrderRequest(String customerId, LocalDate deliveryDate, String deliveryAddress,
                               List<OrderLineRequest> lines) {}

    public record StatusRequest(OrderStatus status) {}

    // ---------- Commands ----------
    public record CreateOrderCommand(@TargetAggregateIdentifier String id, String customerId, LocalDate deliveryDate,
                                     String deliveryAddress, List<OrderLine> lines) {}

    public record ChangeOrderStatusCommand(@TargetAggregateIdentifier String id, OrderStatus status) {}

    // ---------- Events ----------
    public record OrderCreatedEvent(String id, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                                    String deliveryAddress, OrderStatus status, List<OrderLine> lines) {}

    public record OrderStatusChangedEvent(String id, OrderStatus oldStatus, OrderStatus newStatus) {}

    // ---------- Queries ----------
    public record GetAllOrdersQuery() {}

    public record GetOrderByIdQuery(String id) {}

    // ---------- Query responses ----------
    public record OrderDTO(String id, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                           String deliveryAddress, OrderStatus status, double total, List<OrderLine> lines) {}

    public record OrderList(List<OrderDTO> items) {}

    /** Message published on Kafka for the real-time analytics service. */
    public record OrderKafkaEvent(String orderId, String customerId, double total, int items, long timestamp) {}
}

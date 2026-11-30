package ma.enset.order.command.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static ma.enset.order.coreapi.OrderApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/** Event-sourced Order aggregate. It enforces the order status life-cycle. */
@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String id;
    private String customerId;
    private OrderStatus status;
    private List<OrderLine> lines = new ArrayList<>();

    protected OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand cmd) {
        if (cmd.customerId() == null || cmd.customerId().isBlank())
            throw new IllegalArgumentException("An order must belong to a customer");
        if (cmd.lines() == null || cmd.lines().isEmpty())
            throw new IllegalArgumentException("An order must contain at least one line");
        for (OrderLine l : cmd.lines()) {
            if (l.quantity() <= 0) throw new IllegalArgumentException("Quantity must be > 0");
            if (l.discount() < 0 || l.discount() > 100) throw new IllegalArgumentException("Discount must be 0-100");
        }
        LocalDate today = LocalDate.now();
        if (cmd.deliveryDate() != null && cmd.deliveryDate().isBefore(today))
            throw new IllegalArgumentException("Delivery date cannot be in the past");
        apply(new OrderCreatedEvent(cmd.id(), cmd.customerId(), today, cmd.deliveryDate(),
                cmd.deliveryAddress(), OrderStatus.CREATED, cmd.lines()));
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand cmd) {
        if (!status.canMoveTo(cmd.status()))
            throw new IllegalStateException("Transition " + status + " -> " + cmd.status() + " is not allowed");
        apply(new OrderStatusChangedEvent(id, status, cmd.status()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent e) {
        this.id = e.id();
        this.customerId = e.customerId();
        this.status = e.status();
        this.lines = new ArrayList<>(e.lines());
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent e) {
        this.status = e.newStatus();
    }
}

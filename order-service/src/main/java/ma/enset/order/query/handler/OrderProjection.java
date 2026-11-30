package ma.enset.order.query.handler;

import lombok.extern.slf4j.Slf4j;
import ma.enset.order.query.entity.Order;
import ma.enset.order.query.entity.OrderLineEntity;
import ma.enset.order.query.repository.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static ma.enset.order.coreapi.OrderApi.*;

@Component
@Slf4j
@Transactional
public class OrderProjection {

    private final OrderRepository repository;

    public OrderProjection(OrderRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(OrderCreatedEvent e) {
        log.info("Projection <- OrderCreatedEvent {}", e.id());
        Order order = new Order();
        order.setId(e.id());
        order.setCustomerId(e.customerId());
        order.setOrderDate(e.orderDate());
        order.setDeliveryDate(e.deliveryDate());
        order.setDeliveryAddress(e.deliveryAddress());
        order.setStatus(e.status());
        for (OrderLine l : e.lines()) {
            OrderLineEntity line = new OrderLineEntity();
            line.setId(l.id());
            line.setProductId(l.productId());
            line.setProductName(l.productName());
            line.setQuantity(l.quantity());
            line.setUnitPrice(l.unitPrice());
            line.setDiscount(l.discount());
            line.setOrder(order);
            order.getLines().add(line);
        }
        repository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent e) {
        log.info("Projection <- {}", e);
        repository.findById(e.id()).ifPresent(o -> o.setStatus(e.newStatus()));
    }

    @QueryHandler
    public OrderList handle(GetAllOrdersQuery q) {
        return new OrderList(new ArrayList<>(repository.findAllByOrderByOrderDateDesc().stream()
                .map(OrderProjection::toDto).toList()));
    }

    @QueryHandler
    public OrderDTO handle(GetOrderByIdQuery q) {
        return repository.findById(q.id()).map(OrderProjection::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Order " + q.id() + " not found"));
    }

    private static OrderDTO toDto(Order o) {
        List<OrderLine> lines = new ArrayList<>();
        for (OrderLineEntity l : o.getLines()) {
            lines.add(new OrderLine(l.getId(), l.getProductId(), l.getProductName(), l.getQuantity(),
                    l.getUnitPrice(), l.getDiscount()));
        }
        double total = lines.stream().mapToDouble(OrderLine::amount).sum();
        return new OrderDTO(o.getId(), o.getCustomerId(), o.getOrderDate(), o.getDeliveryDate(),
                o.getDeliveryAddress(), o.getStatus(), Math.round(total * 100) / 100.0, lines);
    }
}

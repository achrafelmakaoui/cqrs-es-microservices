package ma.enset.order.command.controller;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ma.enset.order.coreapi.OrderApi.*;

@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody OrderRequest r) {
        List<OrderLine> lines = new ArrayList<>();
        if (r.lines() != null) {
            for (OrderLineRequest l : r.lines()) {
                lines.add(new OrderLine(UUID.randomUUID().toString(), l.productId(), l.productName(),
                        l.quantity(), l.unitPrice(), l.discount()));
            }
        }
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(), r.customerId(),
                r.deliveryDate(), r.deliveryAddress(), lines));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<Object> changeStatus(@PathVariable String id, @RequestBody StatusRequest r) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, r.status()));
    }

    @GetMapping("/events/{id}")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(m -> (Object) m.getPayload()).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> onError(Exception e) {
        Throwable root = e;
        while (root.getCause() != null) root = root.getCause();
        return ResponseEntity.badRequest().body(Map.of("error", String.valueOf(root.getMessage())));
    }
}

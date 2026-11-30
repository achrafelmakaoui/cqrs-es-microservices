package ma.enset.inventory.command.controller;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ma.enset.inventory.coreapi.InventoryApi.*;

@RestController
@RequestMapping("/commands")
public class InventoryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public InventoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/categories")
    public CompletableFuture<String> createCategory(@RequestBody CategoryRequest r) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(), r.name(), r.description()));
    }

    @PostMapping("/products")
    public CompletableFuture<String> createProduct(@RequestBody ProductRequest r) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(),
                r.name(), r.price(), r.quantity(), r.categoryId()));
    }

    @PutMapping("/products/{id}")
    public CompletableFuture<Object> updateProduct(@PathVariable String id, @RequestBody ProductRequest r) {
        return commandGateway.send(new UpdateProductCommand(id, r.name(), r.price(), r.quantity()));
    }

    @PutMapping("/products/{id}/status")
    public CompletableFuture<Object> changeStatus(@PathVariable String id, @RequestBody StatusRequest r) {
        return commandGateway.send(new ChangeProductStatusCommand(id, r.status()));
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

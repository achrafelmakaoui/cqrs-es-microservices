package ma.enset.customer.command.controller;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ma.enset.customer.coreapi.CustomerApi.*;

/** Command side (write model): only sends commands, never reads the database. */
@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CustomerRequest r) {
        return commandGateway.send(new CreateCustomerCommand(UUID.randomUUID().toString(),
                r.name(), r.address(), r.email(), r.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Object> update(@PathVariable String id, @RequestBody CustomerRequest r) {
        return commandGateway.send(new UpdateCustomerCommand(id, r.name(), r.address(), r.email(), r.phone()));
    }

    /** Replays the event stream of an aggregate straight from the event store. */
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

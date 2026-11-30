package ma.enset.customer.command.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.customer.coreapi.CustomerApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Event-sourced aggregate: its state is never stored directly, it is rebuilt
 * from the events kept in Axon Server (Event Sourcing).
 */
@Aggregate
public class CustomerAggregate {

    @AggregateIdentifier
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;

    protected CustomerAggregate() {
        // required by Axon
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand cmd) {
        validate(cmd.name(), cmd.email());
        apply(new CustomerCreatedEvent(cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand cmd) {
        validate(cmd.name(), cmd.email());
        apply(new CustomerUpdatedEvent(cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    private static void validate(String name, String email) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Customer name is required");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("A valid email is required");
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent e) {
        this.id = e.id();
        this.name = e.name();
        this.address = e.address();
        this.email = e.email();
        this.phone = e.phone();
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent e) {
        this.name = e.name();
        this.address = e.address();
        this.email = e.email();
        this.phone = e.phone();
    }
}

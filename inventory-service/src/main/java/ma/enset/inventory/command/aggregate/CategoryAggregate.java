package ma.enset.inventory.command.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.inventory.coreapi.InventoryApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CategoryAggregate {

    @AggregateIdentifier
    private String id;
    private String name;
    private String description;

    protected CategoryAggregate() {
    }

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank())
            throw new IllegalArgumentException("Category name is required");
        apply(new CategoryCreatedEvent(cmd.id(), cmd.name(), cmd.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent e) {
        this.id = e.id();
        this.name = e.name();
        this.description = e.description();
    }
}

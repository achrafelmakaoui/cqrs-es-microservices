package ma.enset.inventory.command.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.inventory.coreapi.InventoryApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String id;
    private String name;
    private double price;
    private int quantity;
    private ProductStatus status;
    private String categoryId;

    protected ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand cmd) {
        validate(cmd.name(), cmd.price(), cmd.quantity());
        ProductStatus initial = cmd.quantity() > 0 ? ProductStatus.DISPONIBLE : ProductStatus.RUPTURE;
        apply(new ProductCreatedEvent(cmd.id(), cmd.name(), cmd.price(), cmd.quantity(), initial, cmd.categoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand cmd) {
        if (status == ProductStatus.ABANDON) throw new IllegalStateException("Product is abandoned");
        validate(cmd.name(), cmd.price(), cmd.quantity());
        ProductStatus newStatus = status;
        if (cmd.quantity() == 0 && status == ProductStatus.DISPONIBLE) newStatus = ProductStatus.RUPTURE;
        if (cmd.quantity() > 0 && status == ProductStatus.RUPTURE) newStatus = ProductStatus.DISPONIBLE;
        apply(new ProductUpdatedEvent(cmd.id(), cmd.name(), cmd.price(), cmd.quantity(), newStatus));
    }

    @CommandHandler
    public void handle(ChangeProductStatusCommand cmd) {
        if (cmd.status() == null) throw new IllegalArgumentException("Status is required");
        if (cmd.status() == status) throw new IllegalStateException("Product is already " + status);
        apply(new ProductStatusChangedEvent(cmd.id(), cmd.status()));
    }

    private static void validate(String name, double price, int quantity) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name is required");
        if (price < 0) throw new IllegalArgumentException("Price must be positive");
        if (quantity < 0) throw new IllegalArgumentException("Quantity must be positive");
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent e) {
        this.id = e.id();
        this.name = e.name();
        this.price = e.price();
        this.quantity = e.quantity();
        this.status = e.status();
        this.categoryId = e.categoryId();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent e) {
        this.name = e.name();
        this.price = e.price();
        this.quantity = e.quantity();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(ProductStatusChangedEvent e) {
        this.status = e.status();
    }
}

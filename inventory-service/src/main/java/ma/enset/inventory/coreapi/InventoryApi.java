package ma.enset.inventory.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.List;

/** Core API of the Inventory bounded context (commands, events, queries, DTOs). */
public final class InventoryApi {
    private InventoryApi() {}

    public enum ProductStatus { DISPONIBLE, RUPTURE, PRODUCTION, ABANDON }

    // ---------- REST inputs ----------
    public record CategoryRequest(String name, String description) {}

    public record ProductRequest(String name, double price, int quantity, String categoryId) {}

    public record StatusRequest(ProductStatus status) {}

    // ---------- Commands ----------
    public record CreateCategoryCommand(@TargetAggregateIdentifier String id, String name, String description) {}

    public record CreateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                       int quantity, String categoryId) {}

    public record UpdateProductCommand(@TargetAggregateIdentifier String id, String name, double price,
                                       int quantity) {}

    public record ChangeProductStatusCommand(@TargetAggregateIdentifier String id, ProductStatus status) {}

    // ---------- Events ----------
    public record CategoryCreatedEvent(String id, String name, String description) {}

    public record ProductCreatedEvent(String id, String name, double price, int quantity, ProductStatus status,
                                      String categoryId) {}

    public record ProductUpdatedEvent(String id, String name, double price, int quantity, ProductStatus status) {}

    public record ProductStatusChangedEvent(String id, ProductStatus status) {}

    // ---------- Queries ----------
    public record GetAllCategoriesQuery() {}

    public record GetAllProductsQuery() {}

    public record GetProductByIdQuery(String id) {}

    // ---------- Query responses ----------
    public record CategoryDTO(String id, String name, String description) {}

    public record ProductDTO(String id, String name, double price, int quantity, ProductStatus status,
                             String categoryId, String categoryName) {}

    public record CategoryList(List<CategoryDTO> items) {}

    public record ProductList(List<ProductDTO> items) {}
}

package ma.enset.inventory.query.handler;

import lombok.extern.slf4j.Slf4j;
import ma.enset.inventory.query.entity.Category;
import ma.enset.inventory.query.entity.Product;
import ma.enset.inventory.query.repository.CategoryRepository;
import ma.enset.inventory.query.repository.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static ma.enset.inventory.coreapi.InventoryApi.*;

@Component
@Slf4j
@Transactional
public class InventoryProjection {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryProjection(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent e) {
        log.info("Projection <- {}", e);
        categoryRepository.save(new Category(e.id(), e.name(), e.description(), new ArrayList<>()));
    }

    @EventHandler
    public void on(ProductCreatedEvent e) {
        log.info("Projection <- {}", e);
        Category category = e.categoryId() == null ? null : categoryRepository.findById(e.categoryId()).orElse(null);
        productRepository.save(new Product(e.id(), e.name(), e.price(), e.quantity(), e.status(), category));
    }

    @EventHandler
    public void on(ProductUpdatedEvent e) {
        log.info("Projection <- {}", e);
        productRepository.findById(e.id()).ifPresent(p -> {
            p.setName(e.name());
            p.setPrice(e.price());
            p.setQuantity(e.quantity());
            p.setStatus(e.status());
        });
    }

    @EventHandler
    public void on(ProductStatusChangedEvent e) {
        log.info("Projection <- {}", e);
        productRepository.findById(e.id()).ifPresent(p -> p.setStatus(e.status()));
    }

    @QueryHandler
    public CategoryList handle(GetAllCategoriesQuery q) {
        return new CategoryList(new ArrayList<>(categoryRepository.findAll().stream()
                .map(c -> new CategoryDTO(c.getId(), c.getName(), c.getDescription())).toList()));
    }

    @QueryHandler
    public ProductList handle(GetAllProductsQuery q) {
        return new ProductList(new ArrayList<>(productRepository.findAll().stream()
                .map(InventoryProjection::toDto).toList()));
    }

    @QueryHandler
    public ProductDTO handle(GetProductByIdQuery q) {
        return productRepository.findById(q.id()).map(InventoryProjection::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Product " + q.id() + " not found"));
    }

    private static ProductDTO toDto(Product p) {
        Category c = p.getCategory();
        return new ProductDTO(p.getId(), p.getName(), p.getPrice(), p.getQuantity(), p.getStatus(),
                c == null ? null : c.getId(), c == null ? null : c.getName());
    }
}

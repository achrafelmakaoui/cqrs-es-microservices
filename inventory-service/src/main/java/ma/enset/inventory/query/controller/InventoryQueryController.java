package ma.enset.inventory.query.controller;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static ma.enset.inventory.coreapi.InventoryApi.*;

@RestController
@RequestMapping("/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public List<CategoryDTO> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.instanceOf(CategoryList.class))
                .join().items();
    }

    @GetMapping("/products")
    public List<ProductDTO> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.instanceOf(ProductList.class))
                .join().items();
    }

    @GetMapping("/products/{id}")
    public ProductDTO product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(ProductDTO.class)).join();
    }
}

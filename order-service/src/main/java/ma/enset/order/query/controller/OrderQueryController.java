package ma.enset.order.query.controller;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static ma.enset.order.coreapi.OrderApi.*;

@RestController
@RequestMapping("/queries/orders")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<OrderDTO> all() {
        return queryGateway.query(new GetAllOrdersQuery(), ResponseTypes.instanceOf(OrderList.class)).join().items();
    }

    @GetMapping("/{id}")
    public OrderDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(OrderDTO.class)).join();
    }
}

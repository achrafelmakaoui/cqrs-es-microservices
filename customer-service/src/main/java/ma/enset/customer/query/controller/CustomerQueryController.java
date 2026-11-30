package ma.enset.customer.query.controller;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static ma.enset.customer.coreapi.CustomerApi.*;

/** Query side REST API: sends queries through the Axon query bus. */
@RestController
@RequestMapping("/queries/customers")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<CustomerDTO> all() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.instanceOf(CustomerList.class))
                .join().items();
    }

    @GetMapping("/{id}")
    public CustomerDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id), ResponseTypes.instanceOf(CustomerDTO.class)).join();
    }
}

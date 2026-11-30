package ma.enset.customer.query.handler;

import lombok.extern.slf4j.Slf4j;
import ma.enset.customer.query.entity.Customer;
import ma.enset.customer.query.repository.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static ma.enset.customer.coreapi.CustomerApi.*;

/**
 * Query side (read model): listens to the events to keep the MySQL projection
 * up to date and answers the queries.
 */
@Component
@Slf4j
@Transactional
public class CustomerProjection {

    private final CustomerRepository repository;

    public CustomerProjection(CustomerRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent e) {
        log.info("Projection <- {}", e);
        repository.save(new Customer(e.id(), e.name(), e.address(), e.email(), e.phone()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent e) {
        log.info("Projection <- {}", e);
        repository.findById(e.id()).ifPresent(c -> {
            c.setName(e.name());
            c.setAddress(e.address());
            c.setEmail(e.email());
            c.setPhone(e.phone());
        });
    }

    @QueryHandler
    public CustomerList handle(GetAllCustomersQuery q) {
        return new CustomerList(new ArrayList<>(repository.findAll().stream().map(CustomerProjection::toDto).toList()));
    }

    @QueryHandler
    public CustomerDTO handle(GetCustomerByIdQuery q) {
        return repository.findById(q.id()).map(CustomerProjection::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Customer " + q.id() + " not found"));
    }

    private static CustomerDTO toDto(Customer c) {
        return new CustomerDTO(c.getId(), c.getName(), c.getAddress(), c.getEmail(), c.getPhone());
    }
}

package ma.enset.customer.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.List;

/**
 * Core API of the Customer bounded context: the commands, events and queries
 * exchanged between the command side and the query side (through Axon Server).
 */
public final class CustomerApi {
    private CustomerApi() {}

    // ---------- DTO (REST input) ----------
    public record CustomerRequest(String name, String address, String email, String phone) {}

    // ---------- Commands ----------
    public record CreateCustomerCommand(@TargetAggregateIdentifier String id, String name, String address,
                                        String email, String phone) {}

    public record UpdateCustomerCommand(@TargetAggregateIdentifier String id, String name, String address,
                                        String email, String phone) {}

    // ---------- Events ----------
    public record CustomerCreatedEvent(String id, String name, String address, String email, String phone) {}

    public record CustomerUpdatedEvent(String id, String name, String address, String email, String phone) {}

    // ---------- Queries ----------
    public record GetAllCustomersQuery() {}

    public record GetCustomerByIdQuery(String id) {}

    // ---------- Query responses ----------
    public record CustomerDTO(String id, String name, String address, String email, String phone) {}

    public record CustomerList(List<CustomerDTO> items) {}
}

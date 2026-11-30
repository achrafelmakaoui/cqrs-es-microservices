package ma.enset.customer.query.repository;

import ma.enset.customer.query.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}

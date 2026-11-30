package ma.enset.inventory.query.repository;

import ma.enset.inventory.query.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}

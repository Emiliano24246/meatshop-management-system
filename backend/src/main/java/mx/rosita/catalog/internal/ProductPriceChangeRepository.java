package mx.rosita.catalog.internal;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPriceChangeRepository extends JpaRepository<ProductPriceChange, UUID> {

    List<ProductPriceChange> findByProductIdOrderByChangedAtAsc(UUID productId);
}

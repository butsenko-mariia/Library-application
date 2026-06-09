package PersistenceLayer.Repositories;

import PersistenceLayer.Models.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface CheckoutRepository extends JpaRepository<Checkout, UUID> {
    List<Checkout> findByReaderIdReader(UUID idReader);
    List<Checkout> findByStatus(String status);
}
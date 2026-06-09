package PersistenceLayer.Repositories;

import PersistenceLayer.Models.InventoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, UUID> {
    @Query("SELECT l FROM InventoryLog l JOIN FETCH l.copy JOIN FETCH l.employee")
    List<InventoryLog> findAllWithRelations();

    List<InventoryLog> findByCopyIdCopy(UUID idCopy);
}
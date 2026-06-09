package PersistenceLayer.Repositories;

import PersistenceLayer.Enums.ReservationStatus;
import PersistenceLayer.Models.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    List<Reservation> findByReaderIdReader(UUID idReader);

    List<Reservation> findByBookCopyIdCopy(UUID idBookCopy);

    List<Reservation> findByStatus(ReservationStatus status);

    Optional<Reservation> findByBookCopyIdCopyAndStatus(UUID idBookCopy, ReservationStatus status);
}
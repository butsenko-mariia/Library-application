package PersistenceLayer.Repositories;

import PersistenceLayer.Models.BookCopy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, UUID> {
    List<BookCopy> findByBookIdBook(UUID idBook);
    List<BookCopy> findByBookIdBookAndStatus(UUID idBook, String status);
    Optional<BookCopy> findByInventoryNumber(String inventoryNumber);
}
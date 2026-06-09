package PersistenceLayer.Repositories;

import PersistenceLayer.Models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID>, JpaSpecificationExecutor<Book> {
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findDistinctByTitleContainingIgnoreCaseOrAuthorsFullNameContainingIgnoreCase(String title, String authorName);
    Optional<Book> findById(UUID uuid);
    boolean existsByIsbn(String isbn);

}

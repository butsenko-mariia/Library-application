package PersistenceLayer;

import PersistenceLayer.Models.Author;
import PersistenceLayer.Models.Book;
import PersistenceLayer.Models.Category;
import PersistenceLayer.Models.Genre;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class BookSpecification {

    public static Specification<Book> hasAuthor(UUID authorId) {
        return (root, query, criteriaBuilder) -> {
            if (authorId == null) return null;
            Join<Book, Author> authors = root.join("authors");
            return criteriaBuilder.equal(authors.get("idAuthor"), authorId);
        };
    }

    public static Specification<Book> hasGenre(UUID genreId) {
        return (root, query, criteriaBuilder) -> {
            if (genreId == null) return null;
            Join<Book, Genre> genres = root.join("genres");
            return criteriaBuilder.equal(genres.get("idGenre"), genreId);
        };
    }

    public static Specification<Book> hasCategory(UUID categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) return null;
            Join<Book, Category> categories = root.join("categories");
            return criteriaBuilder.equal(categories.get("idCategory"), categoryId);
        };
    }

    public static Specification<Book> titleContains(String title) {
        return (root, query, criteriaBuilder) -> {
            if (title == null || title.isEmpty()) return null;
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }
}
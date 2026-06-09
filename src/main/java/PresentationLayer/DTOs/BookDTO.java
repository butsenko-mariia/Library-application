package PresentationLayer.DTOs;

import PersistenceLayer.Enums.BookCopyStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Data
public class BookDTO {
    private UUID idBook;
    private String title;
    private Integer publishYear;
    private String publisher;
    private String isbn;
    private String annotation;

    private String status;
    private Set<AuthorDTO> authors;
    private Set<GenreDTO> genres;
    private Set<CategoryDTO> categories;
    private Set<BookCopyDTO> copies;
    private String imageUrl;
    private Integer availableCopies;
}

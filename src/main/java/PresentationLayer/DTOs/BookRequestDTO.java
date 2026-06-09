package PresentationLayer.DTOs;

import lombok.Data;
import java.util.Set;
import java.util.UUID;

@Data
public class BookRequestDTO {
    private String title;
    private Integer publishYear;
    private String publisher;
    private String isbn;
    private String annotation;
    private String status;
    private String imageUrl;
    private Set<UUID> authorIds;
    private Set<UUID> genreIds;
    private Set<UUID> categoryIds;
}
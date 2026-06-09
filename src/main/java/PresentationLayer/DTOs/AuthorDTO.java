package PresentationLayer.DTOs;

import lombok.Data;
import java.util.UUID;

@Data
public class AuthorDTO {
    private UUID idAuthor;
    private String fullName;
    private String annotation;
    private String imageUrl;
}
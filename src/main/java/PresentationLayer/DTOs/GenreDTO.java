package PresentationLayer.DTOs;

import lombok.Data;
import java.util.UUID;

@Data
public class GenreDTO {
    private UUID idGenre;
    private String name;
    private String annotation;
    private String imageUrl;
}
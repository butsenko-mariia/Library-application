package PresentationLayer.DTOs;

import lombok.Data;
import java.util.UUID;

@Data
public class CategoryDTO {
    private UUID idCategory;
    private String name;
    private String annotation;
    private String imageUrl;
}
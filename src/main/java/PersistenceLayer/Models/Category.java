package PersistenceLayer.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "categories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_category", updatable = false, nullable = false)
    private UUID idCategory;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "annotation", columnDefinition = "TEXT")
    private String annotation;

    @JsonIgnore
    @ManyToMany(mappedBy = "categories")
    private Set<Book> books;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;
}
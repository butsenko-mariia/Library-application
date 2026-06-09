package PersistenceLayer.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "authors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_author", updatable = false, nullable = false)
    private UUID idAuthor;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "annotation", columnDefinition = "TEXT")
    private String annotation;

    @JsonIgnore
    @ManyToMany(mappedBy = "authors")
    private Set<Book> books;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;
}
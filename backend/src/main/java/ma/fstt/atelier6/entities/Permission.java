package ma.fstt.atelier6.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Un droit (permission) elementaire, ex : USER_READ, USER_WRITE.
 */
@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String name;

    private String description;
}

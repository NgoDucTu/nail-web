package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "scent_category")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScentCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Ánh xạ tường minh sang cột is_active
    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Tránh StackOverflow khi toString/equals với bidirectional relation
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Track> tracks;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

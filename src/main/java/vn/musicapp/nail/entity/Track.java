package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "track")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ScentCategory category;

    // Loại trải nghiệm: FK đến bảng experience_type
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experience_type_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ExperienceType experienceType;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String filePath;

    private Integer durationSeconds;

    @Builder.Default
    private int trackOrder = 0;

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onUpload() {
        uploadedAt = LocalDateTime.now();
    }
}

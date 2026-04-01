package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "session_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ScentCategory category;

    // Loại trải nghiệm: FK đến bảng experience_type
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experience_type_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ExperienceType experienceType;

    private Integer actualMinutes;

    @Column(nullable = false)
    private LocalDateTime usedAt;

    @PrePersist
    protected void onCreate() {
        usedAt = LocalDateTime.now();
    }
}

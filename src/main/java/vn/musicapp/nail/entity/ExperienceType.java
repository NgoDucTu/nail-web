package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "experience_type")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // Tên duy nhất, ví dụ: "Thiền hướng dẫn", "Nhạc thư giãn", ...
    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    private String phone;

    private String email;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Tự động set thời gian tạo
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

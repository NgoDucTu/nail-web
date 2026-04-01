package vn.musicapp.nail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ipad_device")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpadDevice {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private Integer seatNumber;

    private String name;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private IpadStatus status = IpadStatus.IDLE;

    // Cập nhật mỗi khi iPad gọi API
    private LocalDateTime lastSeenAt;
}

package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;
import vn.musicapp.nail.entity.SessionStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class ActiveSessionResponse {

    private String sessionId;
    private SessionStatus status;

    // iPad
    private String ipadId;
    private Integer seatNumber;

    // Khách hàng
    private String customerId;
    private String customerName;

    // Trải nghiệm
    private String categoryName;
    private String experienceTypeId;
    private String experienceTypeName;
    private int durationMinutes;
    private LocalDateTime startedAt;

    // Số giây còn lại (null nếu chưa bắt đầu)
    private Long remainingSeconds;
}

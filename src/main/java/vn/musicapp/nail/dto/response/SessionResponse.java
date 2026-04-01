package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;
import vn.musicapp.nail.entity.SessionStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class SessionResponse {

    private String id;
    private String customerId;
    private String customerName;
    private String ipadId;
    private Integer seatNumber;
    private String categoryId;
    private String categoryName;
    private String experienceTypeId;
    private String experienceTypeName;
    private int durationMinutes;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private SessionStatus status;
    private LocalDateTime createdAt;
}

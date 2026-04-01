package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;
import vn.musicapp.nail.entity.IpadStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class IpadResponse {

    private String id;
    private Integer seatNumber;
    private String name;
    private IpadStatus status;
    private LocalDateTime lastSeenAt;
    private SessionResponse currentSession;
}

package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SessionHistoryResponse {

    private String id;
    private String sessionId;
    private String categoryName;
    private String experienceTypeId;
    private String experienceTypeName;
    private Integer actualMinutes;
    private LocalDateTime usedAt;
}

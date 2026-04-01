package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TrackResponse {

    private String id;
    private String categoryId;
    private String title;
    private String filePath;
    private Integer durationSeconds;
    private String experienceTypeId;
    private String experienceTypeName;
    private int trackOrder;
    private boolean active;
    private LocalDateTime uploadedAt;
}

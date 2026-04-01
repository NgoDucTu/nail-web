package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ExperienceTypeResponse {

    private String id;
    private String name;
    private String description;
    private boolean active;
    private int displayOrder;
    private LocalDateTime createdAt;
}

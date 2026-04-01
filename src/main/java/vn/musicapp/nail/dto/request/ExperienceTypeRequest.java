package vn.musicapp.nail.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExperienceTypeRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private Integer displayOrder;
}

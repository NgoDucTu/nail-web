package vn.musicapp.nail.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSessionRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "iPad ID is required")
    private String ipadId;

    @NotBlank(message = "Category ID is required")
    private String categoryId;

    @NotBlank(message = "Experience type ID is required")
    private String experienceTypeId;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;
}

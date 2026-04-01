package vn.musicapp.nail.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExtendSessionRequest {

    @NotNull(message = "Additional minutes is required")
    @Min(value = 1, message = "Must extend by at least 1 minute")
    private Integer additionalMinutes;
}

package vn.musicapp.nail.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IpadRequest {

    @NotNull(message = "Seat number is required")
    private Integer seatNumber;

    private String name;
}

package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CustomerResponse {

    private String id;
    private String name;
    private String phone;
    private String email;
    private LocalDateTime createdAt;
}

package vn.musicapp.nail.dto.response;

import lombok.Builder;
import lombok.Data;
import vn.musicapp.nail.entity.WebSocketEventType;

import java.time.LocalDateTime;

@Data
@Builder
public class WebSocketMessage {

    private WebSocketEventType event;
    private Object data;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}

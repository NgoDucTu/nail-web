package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import vn.musicapp.nail.dto.response.WebSocketMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToIpad(Integer seatNumber, WebSocketMessage message) {
        String destination = "/topic/ipad/" + seatNumber;
        log.debug("WS → {} : {}", destination, message.getEvent());
        messagingTemplate.convertAndSend(destination, message);
    }

    public void notifyAdmin(Object payload) {
        log.debug("WS → /topic/admin/ipads");
        messagingTemplate.convertAndSend("/topic/admin/ipads", payload);
    }
}

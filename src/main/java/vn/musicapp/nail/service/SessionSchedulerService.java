package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionSchedulerService {

    private final SessionService sessionService;

    // Kiểm tra session hết giờ mỗi 10 giây
    @Scheduled(fixedDelay = 10_000)
    public void checkExpiredSessions() {
        sessionService.checkAndExpireSessions();
    }
}

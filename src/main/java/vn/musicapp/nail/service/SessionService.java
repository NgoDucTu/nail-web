package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.musicapp.nail.dto.request.CreateSessionRequest;
import vn.musicapp.nail.dto.request.ExtendSessionRequest;
import vn.musicapp.nail.dto.response.ActiveSessionResponse;
import vn.musicapp.nail.dto.response.SessionResponse;
import vn.musicapp.nail.dto.response.WebSocketMessage;
import vn.musicapp.nail.entity.*;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final SessionRepository sessionRepository;
    private final CustomerRepository customerRepository;
    private final IpadDeviceRepository ipadRepository;
    private final ScentCategoryRepository categoryRepository;
    private final SessionHistoryRepository historyRepository;
    private final ExperienceTypeService experienceTypeService;
    private final WebSocketService webSocketService;

    @Transactional
    public SessionResponse create(CreateSessionRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ApiException(ErrorCode.CUSTOMER_NOT_FOUND));
        IpadDevice ipad = ipadRepository.findById(request.getIpadId())
                .orElseThrow(() -> new ApiException(ErrorCode.IPAD_NOT_FOUND));
        ScentCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND));
        ExperienceType experienceType = experienceTypeService.findEntityById(request.getExperienceTypeId());

        if (ipad.getStatus() != IpadStatus.IDLE) {
            throw new ApiException(ErrorCode.IPAD_NOT_AVAILABLE,
                    "iPad seat " + ipad.getSeatNumber() + " is not available (status: " + ipad.getStatus() + ")");
        }

        Session session = Session.builder()
                .customer(customer).ipad(ipad).category(category)
                .experienceType(experienceType)
                .durationMinutes(request.getDurationMinutes())
                .status(SessionStatus.WAITING).build();
        sessionRepository.save(session);

        ipad.setStatus(IpadStatus.WAITING);
        ipadRepository.save(ipad);

        webSocketService.sendToIpad(ipad.getSeatNumber(), WebSocketMessage.builder()
                .event(WebSocketEventType.SESSION_READY)
                .data(buildSessionPayload(session)).build());
        webSocketService.notifyAdmin(buildIpadPayload(ipad));

        return toResponse(session);
    }

    @Transactional
    public SessionResponse start(String sessionId) {
        Session session = findById(sessionId);
        if (session.getStatus() != SessionStatus.WAITING) {
            throw new ApiException(ErrorCode.SESSION_NOT_WAITING);
        }

        session.setStatus(SessionStatus.ACTIVE);
        session.setStartedAt(LocalDateTime.now());
        sessionRepository.save(session);

        IpadDevice ipad = session.getIpad();
        ipad.setStatus(IpadStatus.ACTIVE);
        ipadRepository.save(ipad);

        webSocketService.sendToIpad(ipad.getSeatNumber(), WebSocketMessage.builder()
                .event(WebSocketEventType.SESSION_STARTED)
                .data(buildSessionPayload(session)).build());
        webSocketService.notifyAdmin(buildIpadPayload(ipad));

        return toResponse(session);
    }

    @Transactional
    public SessionResponse extend(String sessionId, ExtendSessionRequest request) {
        Session session = findById(sessionId);
        if (session.getStatus() != SessionStatus.ACTIVE && session.getStatus() != SessionStatus.WAITING) {
            throw new ApiException(ErrorCode.SESSION_CANNOT_EXTEND,
                    "Cannot extend session with status: " + session.getStatus());
        }

        session.setDurationMinutes(session.getDurationMinutes() + request.getAdditionalMinutes());
        sessionRepository.save(session);

        webSocketService.sendToIpad(session.getIpad().getSeatNumber(), WebSocketMessage.builder()
                .event(WebSocketEventType.SESSION_EXTENDED)
                .data(buildSessionPayload(session)).build());

        return toResponse(session);
    }

    @Transactional
    public SessionResponse end(String sessionId) {
        Session session = findById(sessionId);
        if (session.getStatus() != SessionStatus.ACTIVE && session.getStatus() != SessionStatus.WAITING) {
            throw new ApiException(ErrorCode.SESSION_ALREADY_ENDED);
        }
        endInternal(session, SessionStatus.ENDED);
        return toResponse(session);
    }

    @Transactional
    public void endInternal(Session session, SessionStatus finalStatus) {
        session.setStatus(finalStatus);
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);

        int actualMinutes = 0;
        if (session.getStartedAt() != null) {
            actualMinutes = (int) Duration.between(session.getStartedAt(), session.getEndedAt()).toMinutes();
        }

        historyRepository.save(SessionHistory.builder()
                .session(session).customer(session.getCustomer())
                .category(session.getCategory()).experienceType(session.getExperienceType())
                .actualMinutes(actualMinutes).build());

        IpadDevice ipad = session.getIpad();
        ipad.setStatus(IpadStatus.IDLE);
        ipadRepository.save(ipad);

        WebSocketEventType event = finalStatus == SessionStatus.EXPIRED
                ? WebSocketEventType.SESSION_EXPIRED : WebSocketEventType.SESSION_ENDED;

        webSocketService.sendToIpad(ipad.getSeatNumber(), WebSocketMessage.builder()
                .event(event).data(Map.of("sessionId", session.getId())).build());
        webSocketService.notifyAdmin(buildIpadPayload(ipad));
    }

    @Transactional
    public void checkAndExpireSessions() {
        LocalDateTime now = LocalDateTime.now();
        for (Session session : sessionRepository.findByStatus(SessionStatus.ACTIVE)) {
            if (session.getStartedAt() == null) continue;
            LocalDateTime expiresAt = session.getStartedAt().plusMinutes(session.getDurationMinutes());
            if (now.isAfter(expiresAt)) {
                log.info("Expiring session {} (seat {})", session.getId(),
                        session.getIpad().getSeatNumber());
                endInternal(session, SessionStatus.EXPIRED);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ActiveSessionResponse> getActiveSessions() {
        return sessionRepository
                .findByStatusIn(List.of(SessionStatus.ACTIVE, SessionStatus.WAITING))
                .stream().map(this::toActiveResponse).toList();
    }

    @Transactional
    public SessionResponse getByIpadSeatNumber(Integer seatNumber) {
        ipadRepository.findBySeatNumber(seatNumber).ifPresent(ipad -> {
            ipad.setLastSeenAt(LocalDateTime.now());
            ipadRepository.save(ipad);
        });
        return toResponse(sessionRepository.findActiveByIpadSeatNumber(seatNumber)
                .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_ACTIVE_FOR_SEAT,
                        "No active session for seat " + seatNumber)));
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private Session findById(String id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.SESSION_NOT_FOUND,
                        "Session not found: " + id));
    }

    private SessionResponse toResponse(Session s) {
        return SessionResponse.builder()
                .id(s.getId())
                .customerId(s.getCustomer() != null ? s.getCustomer().getId() : null)
                .customerName(s.getCustomer() != null ? s.getCustomer().getName() : null)
                .ipadId(s.getIpad() != null ? s.getIpad().getId() : null)
                .seatNumber(s.getIpad() != null ? s.getIpad().getSeatNumber() : null)
                .categoryId(s.getCategory() != null ? s.getCategory().getId() : null)
                .categoryName(s.getCategory() != null ? s.getCategory().getName() : null)
                .experienceTypeId(s.getExperienceType() != null ? s.getExperienceType().getId() : null)
                .experienceTypeName(s.getExperienceType() != null ? s.getExperienceType().getName() : null)
                .durationMinutes(s.getDurationMinutes())
                .startedAt(s.getStartedAt()).endedAt(s.getEndedAt())
                .status(s.getStatus()).createdAt(s.getCreatedAt()).build();
    }

    private ActiveSessionResponse toActiveResponse(Session s) {
        Long remainingSeconds = null;
        if (s.getStartedAt() != null && s.getStatus() == SessionStatus.ACTIVE) {
            LocalDateTime expiresAt = s.getStartedAt().plusMinutes(s.getDurationMinutes());
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), expiresAt).getSeconds());
        }
        return ActiveSessionResponse.builder()
                .sessionId(s.getId()).status(s.getStatus())
                .ipadId(s.getIpad() != null ? s.getIpad().getId() : null)
                .seatNumber(s.getIpad() != null ? s.getIpad().getSeatNumber() : null)
                .customerId(s.getCustomer() != null ? s.getCustomer().getId() : null)
                .customerName(s.getCustomer() != null ? s.getCustomer().getName() : null)
                .categoryName(s.getCategory() != null ? s.getCategory().getName() : null)
                .experienceTypeId(s.getExperienceType() != null ? s.getExperienceType().getId() : null)
                .experienceTypeName(s.getExperienceType() != null ? s.getExperienceType().getName() : null)
                .durationMinutes(s.getDurationMinutes())
                .startedAt(s.getStartedAt()).remainingSeconds(remainingSeconds).build();
    }

    private Map<String, Object> buildSessionPayload(Session s) {
        return Map.of(
                "sessionId", s.getId(),
                "durationMinutes", s.getDurationMinutes(),
                "experienceTypeName", s.getExperienceType() != null ? s.getExperienceType().getName() : "",
                "categoryName", s.getCategory() != null ? s.getCategory().getName() : "",
                "startedAt", s.getStartedAt() != null ? s.getStartedAt().toString() : ""
        );
    }

    private Map<String, Object> buildIpadPayload(IpadDevice ipad) {
        return Map.of("ipadId", ipad.getId(), "seatNumber", ipad.getSeatNumber(),
                "status", ipad.getStatus().name());
    }
}

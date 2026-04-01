package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.musicapp.nail.dto.request.IpadRequest;
import vn.musicapp.nail.dto.response.IpadResponse;
import vn.musicapp.nail.dto.response.SessionResponse;
import vn.musicapp.nail.entity.IpadDevice;
import vn.musicapp.nail.entity.Session;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.IpadDeviceRepository;
import vn.musicapp.nail.repository.SessionRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IpadService {

    private final IpadDeviceRepository ipadRepository;
    private final SessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public List<IpadResponse> findAll() {
        return ipadRepository.findAll().stream().map(ipad -> {
            Optional<Session> active = sessionRepository.findActiveByIpadId(ipad.getId());
            return toResponse(ipad, active.map(this::toSessionResponse).orElse(null));
        }).toList();
    }

    @Transactional
    public IpadResponse create(IpadRequest request) {
        if (ipadRepository.existsBySeatNumber(request.getSeatNumber())) {
            throw new ApiException(ErrorCode.IPAD_SEAT_DUPLICATE,
                    "Seat number " + request.getSeatNumber() + " already exists");
        }
        IpadDevice ipad = IpadDevice.builder()
                .seatNumber(request.getSeatNumber()).name(request.getName()).build();
        return toResponse(ipadRepository.save(ipad), null);
    }

    private IpadResponse toResponse(IpadDevice ipad, SessionResponse currentSession) {
        return IpadResponse.builder()
                .id(ipad.getId()).seatNumber(ipad.getSeatNumber()).name(ipad.getName())
                .status(ipad.getStatus()).lastSeenAt(ipad.getLastSeenAt())
                .currentSession(currentSession).build();
    }

    private SessionResponse toSessionResponse(Session s) {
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
}

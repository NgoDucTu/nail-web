package vn.musicapp.nail.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.musicapp.nail.dto.ApiResponse;
import vn.musicapp.nail.dto.request.CreateSessionRequest;
import vn.musicapp.nail.dto.request.ExtendSessionRequest;
import vn.musicapp.nail.dto.response.ActiveSessionResponse;
import vn.musicapp.nail.dto.response.SessionResponse;
import vn.musicapp.nail.service.SessionService;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> create(
            @Valid @RequestBody CreateSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Session created", sessionService.create(request)));
    }

    // Public: iPad bấm START
    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<SessionResponse>> start(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Session started", sessionService.start(id)));
    }

    @PostMapping("/{id}/extend")
    public ResponseEntity<ApiResponse<SessionResponse>> extend(
            @PathVariable String id, @Valid @RequestBody ExtendSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Session extended", sessionService.extend(id, request)));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<ApiResponse<SessionResponse>> end(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Session ended", sessionService.end(id)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ActiveSessionResponse>>> getActive() {
        return ResponseEntity.ok(ApiResponse.ok(sessionService.getActiveSessions()));
    }

    // Public: iPad lấy session của mình theo seatNumber
    @GetMapping("/ipad/{seatNumber}")
    public ResponseEntity<ApiResponse<SessionResponse>> getByIpad(@PathVariable Integer seatNumber) {
        return ResponseEntity.ok(ApiResponse.ok(sessionService.getByIpadSeatNumber(seatNumber)));
    }
}

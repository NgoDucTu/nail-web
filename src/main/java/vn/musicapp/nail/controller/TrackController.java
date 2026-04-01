package vn.musicapp.nail.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.musicapp.nail.dto.ApiResponse;
import vn.musicapp.nail.dto.request.TrackUpdateRequest;
import vn.musicapp.nail.dto.response.TrackResponse;
import vn.musicapp.nail.service.TrackService;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class TrackController {

    private final TrackService trackService;

    @PostMapping("/api/categories/{categoryId}/tracks")
    public ResponseEntity<ApiResponse<TrackResponse>> upload(
            @PathVariable String categoryId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("experienceTypeId") String experienceTypeId,
            @RequestParam(value = "trackOrder", required = false) Integer trackOrder) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Track uploaded",
                        trackService.upload(categoryId, file, title, experienceTypeId, trackOrder)));
    }

    @PutMapping("/api/tracks/{id}")
    public ResponseEntity<ApiResponse<TrackResponse>> update(
            @PathVariable String id, @RequestBody TrackUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Track updated", trackService.update(id, request)));
    }

    @DeleteMapping("/api/tracks/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        trackService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Track deleted", null));
    }

    // Public: iPad stream MP3 với HTTP Range support
    @GetMapping("/api/tracks/{id}/stream")
    public ResponseEntity<ResourceRegion> stream(
            @PathVariable String id,
            @RequestHeader HttpHeaders headers) throws IOException {
        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(trackService.streamTrack(id, headers));
    }
}

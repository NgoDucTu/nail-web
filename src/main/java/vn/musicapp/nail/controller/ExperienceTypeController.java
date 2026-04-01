package vn.musicapp.nail.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.musicapp.nail.dto.ApiResponse;
import vn.musicapp.nail.dto.request.ExperienceTypeRequest;
import vn.musicapp.nail.dto.response.ExperienceTypeResponse;
import vn.musicapp.nail.service.ExperienceTypeService;

import java.util.List;

@RestController
@RequestMapping("/api/experience-types")
@RequiredArgsConstructor
public class ExperienceTypeController {

    private final ExperienceTypeService experienceTypeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExperienceTypeResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(experienceTypeService.findAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExperienceTypeResponse>> create(
            @Valid @RequestBody ExperienceTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Experience type created", experienceTypeService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExperienceTypeResponse>> update(
            @PathVariable String id, @Valid @RequestBody ExperienceTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Experience type updated",
                experienceTypeService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        experienceTypeService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Experience type deleted", null));
    }
}

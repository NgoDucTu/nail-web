package vn.musicapp.nail.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.musicapp.nail.dto.ApiResponse;
import vn.musicapp.nail.dto.request.IpadRequest;
import vn.musicapp.nail.dto.response.IpadResponse;
import vn.musicapp.nail.service.IpadService;

import java.util.List;

@RestController
@RequestMapping("/api/ipads")
@RequiredArgsConstructor
public class IpadController {

    private final IpadService ipadService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IpadResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(ipadService.findAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IpadResponse>> create(@Valid @RequestBody IpadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("iPad registered", ipadService.create(request)));
    }
}

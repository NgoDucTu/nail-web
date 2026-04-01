package vn.musicapp.nail.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.musicapp.nail.dto.ApiResponse;
import vn.musicapp.nail.dto.request.CustomerRequest;
import vn.musicapp.nail.dto.response.CustomerResponse;
import vn.musicapp.nail.dto.response.SessionHistoryResponse;
import vn.musicapp.nail.service.CustomerService;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> search(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.search(search)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(
            @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Customer created", customerService.create(request)));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<SessionHistoryResponse>>> history(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getHistory(id)));
    }
}

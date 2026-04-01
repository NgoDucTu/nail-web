package vn.musicapp.nail.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> {

    private boolean success;
    private String errorCode;   // null khi thành công, tên ErrorCode enum khi lỗi
    private String message;
    private T data;

    // ── Success helpers ─────────────────────────────────────────────────

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true).message("Success").data(data).build();
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true).message(message).data(data).build();
    }

    // ── Error helpers ────────────────────────────────────────────────────

    public static <T> ApiResponse<T> error(String errorCode, String message) {
        return ApiResponse.<T>builder()
                .success(false).errorCode(errorCode).message(message).build();
    }
}

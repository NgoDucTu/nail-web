package vn.musicapp.nail.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Danh sách mã lỗi tập trung cho toàn bộ ứng dụng.
 * Mỗi mã gồm: HTTP status + message mặc định.
 */
@Getter
public enum ErrorCode {

    // ── Auth ──────────────────────────────────────────────────────────────
    INVALID_CREDENTIALS         (HttpStatus.UNAUTHORIZED,            "Invalid username or password"),
    INVALID_TOKEN               (HttpStatus.UNAUTHORIZED,            "Invalid or expired token"),
    TOKEN_NOT_REFRESH           (HttpStatus.BAD_REQUEST,             "Provided token is not a refresh token"),

    // ── Customer ──────────────────────────────────────────────────────────
    CUSTOMER_NOT_FOUND          (HttpStatus.NOT_FOUND,               "Customer not found"),

    // ── Scent Category ────────────────────────────────────────────────────
    CATEGORY_NOT_FOUND          (HttpStatus.NOT_FOUND,               "Category not found"),

    // ── Experience Type ───────────────────────────────────────────────────
    EXPERIENCE_TYPE_NOT_FOUND   (HttpStatus.NOT_FOUND,               "Experience type not found"),
    EXPERIENCE_TYPE_NAME_DUPLICATE (HttpStatus.CONFLICT,             "Experience type name already exists"),

    // ── Track ─────────────────────────────────────────────────────────────
    TRACK_NOT_FOUND             (HttpStatus.NOT_FOUND,               "Track not found"),
    TRACK_FILE_EMPTY            (HttpStatus.BAD_REQUEST,             "File is empty"),
    TRACK_FILE_SAVE_FAILED      (HttpStatus.INTERNAL_SERVER_ERROR,   "Failed to save track file"),

    // ── iPad ──────────────────────────────────────────────────────────────
    IPAD_NOT_FOUND              (HttpStatus.NOT_FOUND,               "iPad not found"),
    IPAD_SEAT_DUPLICATE         (HttpStatus.CONFLICT,                "Seat number already exists"),
    IPAD_NOT_AVAILABLE          (HttpStatus.BAD_REQUEST,             "iPad is not available"),

    // ── Session ───────────────────────────────────────────────────────────
    SESSION_NOT_FOUND           (HttpStatus.NOT_FOUND,               "Session not found"),
    SESSION_NOT_WAITING         (HttpStatus.BAD_REQUEST,             "Session is not in WAITING status"),
    SESSION_ALREADY_ENDED       (HttpStatus.BAD_REQUEST,             "Session is already ended"),
    SESSION_CANNOT_EXTEND       (HttpStatus.BAD_REQUEST,             "Cannot extend session with current status"),
    SESSION_NOT_ACTIVE_FOR_SEAT (HttpStatus.NOT_FOUND,               "No active session for this seat"),

    // ── General ───────────────────────────────────────────────────────────
    VALIDATION_FAILED           (HttpStatus.BAD_REQUEST,             "Validation failed"),
    ACCESS_DENIED               (HttpStatus.FORBIDDEN,               "Access denied"),
    INTERNAL_ERROR              (HttpStatus.INTERNAL_SERVER_ERROR,   "Internal server error");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }
}

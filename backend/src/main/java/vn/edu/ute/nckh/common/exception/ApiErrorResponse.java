package vn.edu.ute.nckh.common.exception;

public record ApiErrorResponse(
        String code,
        String message,
        Object details
) {
}

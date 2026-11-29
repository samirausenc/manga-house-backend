package com.mangahouse.backend.exception;

import java.util.List;

public record ErrorResponse(String mensaje, List<String> errores) {
}

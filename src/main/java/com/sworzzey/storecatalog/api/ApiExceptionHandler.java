package com.sworzzey.storecatalog.api;

import com.sworzzey.storecatalog.serialization.VersionTooNewException;
import com.sworzzey.storecatalog.service.InvalidCatalogFileException;
import com.sworzzey.storecatalog.service.ReadOnlyProductException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleValidation(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleHttpError(ResponseStatusException exception) {
        return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), exception.getReason());
    }

    @ExceptionHandler(ReadOnlyProductException.class)
    public ProblemDetail handleReadOnly(ReadOnlyProductException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
    }

    @ExceptionHandler(InvalidCatalogFileException.class)
    public ProblemDetail handleInvalidCatalogFile(InvalidCatalogFileException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(IOException.class)
    public ProblemDetail handleIo(IOException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось выполнить файловую операцию на сервере");
    }

    @ExceptionHandler(VersionTooNewException.class)
    public ProblemDetail handleVersionTooNew(VersionTooNewException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setProperty("code", "VERSION_TOO_NEW");
        return problem;
    }
}

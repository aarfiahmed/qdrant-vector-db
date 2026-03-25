package com.app;

import com.app.exception.ApplicationException;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
@Log4j2
public class ApplicationExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public Map<String, String> handleApplicationException(ApplicationException ex){
        log.error(ex);
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public Map<String, String> handleRuntimeException(RuntimeException ex){
        log.error(ex);
        return Map.of("error", ex.getMessage());
    }
}

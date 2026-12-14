package ca.hccis.fortnite.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns invalid requests to the match REST service into a 400 response with
 * a JSON body that lists what was wrong with each field.
 *
 * Example body:
 * {"status":400,"error":"Bad Request","message":"...","fieldErrors":{"currentRank":"Rank must be ..."}}
 *
 * @author BP
 * @since 20261213
 */
@RestControllerAdvice(assignableTypes = MatchEntryService.class)
public class RestExceptionHandler {

    /**
     * Handles a request body which fails the validation rules on MatchEntry.
     *
     * @param ex exception holding the validation errors
     * @return 400 with each field and its message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidMatch(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        for (ObjectError error : ex.getBindingResult().getGlobalErrors()) {
            fieldErrors.putIfAbsent(error.getObjectName(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(buildBody("The match could not be saved because some values are not valid", fieldErrors));
    }

    /**
     * Handles a request body which is missing or cannot be read as a match
     * (for example, text where a number is expected).
     *
     * @param ex exception describing the problem
     * @return 400 with a message
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(buildBody("The request body is missing or contains a value of the wrong type", new LinkedHashMap<>()));
    }

    private Map<String, Object> buildBody(String message, Map<String, String> fieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 400);
        body.put("error", "Bad Request");
        body.put("message", message);
        body.put("fieldErrors", fieldErrors);
        return body;
    }
}
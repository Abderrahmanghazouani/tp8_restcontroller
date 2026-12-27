package ma.rest.spring.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Gestion centralisee des erreurs (point "Gerer les exceptions" de l'etape 12)
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Corps JSON/XML illisible (ex. type inconnu) -> 400 avec un message clair
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> badBody(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erreur", "Corps de requete invalide", "detail", String.valueOf(e.getMostSpecificCause().getMessage())));
    }
}

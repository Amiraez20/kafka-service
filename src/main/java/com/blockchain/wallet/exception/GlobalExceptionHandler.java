package com.blockchain.wallet.exception;

import com.blockchain.wallet.dto.WalletDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des erreurs API
 * Retourne toujours un objet ApiResponse formaté
 * Membre 1 - Backend Architect
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<WalletDTO.ApiResponse<String>> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("Erreur validation : {}", ex.getMessage());
        return ResponseEntity.badRequest().body(error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<WalletDTO.ApiResponse<String>> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " : " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(error("Validation échouée — " + errors));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<WalletDTO.ApiResponse<String>> handleRuntime(RuntimeException ex) {
        log.error("Erreur serveur : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error("Erreur interne : " + ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<WalletDTO.ApiResponse<String>> handleGeneric(Exception ex) {
        log.error("Erreur inattendue : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error("Erreur inattendue : " + ex.getMessage()));
    }

    private WalletDTO.ApiResponse<String> error(String message) {
        return WalletDTO.ApiResponse.<String>builder()
                .success(false).message(message).data(null)
                .timestamp(LocalDateTime.now().toString()).build();
    }
}

package com.sena.adso.controller;

import com.sena.adso.model.Prestamo;
import com.sena.adso.repository.PrestamoRepository;
import com.sena.adso.service.FirmaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/firmas")
public class FirmaController {

    @Autowired
    private FirmaService firmaService;

    @Autowired
    private PrestamoRepository prestamoRepository; // <-- Inyectamos el repositorio

    // DTOs
    public static class OtpRequest {
        public Integer referenciaId;
        public String firmante;
    }

    public static class VerificarRequest {
        public Integer referenciaId;
        public String firmante;
        public String codigoOtp;
    }

    // 1. NUEVO ENDPOINT: Listar préstamos pendientes de firma
    @GetMapping("/prestamos-pendientes")
    public ResponseEntity<?> listarPendientes() {
        try {
            // Buscamos todos los préstamos y filtramos los que están en estado "solicitado"
            List<Prestamo> pendientes = prestamoRepository.findAll().stream()
                    .filter(p -> "solicitado".equalsIgnoreCase(p.getEstado()))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pendientes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. Endpoint para generar y enviar el OTP (Twilio)
    @PostMapping("/otp")
    public ResponseEntity<?> enviarOtp(@RequestBody OtpRequest request) {
        try {
            FirmaService.FirmaDemoResponse response = firmaService.enviarOtp(
                request.referenciaId, request.firmante
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 3. Endpoint para validar el OTP y firmar
    @PostMapping("/verificar")
    public ResponseEntity<?> verificarOtp(@RequestBody VerificarRequest request) {
        try {
            FirmaService.VerificacionResponse response = firmaService.verificarOtp(
                request.referenciaId, request.firmante, request.codigoOtp
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
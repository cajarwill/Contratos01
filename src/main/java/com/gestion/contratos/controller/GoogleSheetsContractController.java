package com.gestion.contratos.controller;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.service.GoogleSheetsContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * Controlador para acceder a los datos de contratos desde Google Sheets.
 */
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/sheets/contracts")
@CrossOrigin
public class GoogleSheetsContractController {

    private final GoogleSheetsContractService googleSheetsContractService;

    @Autowired
    public GoogleSheetsContractController(GoogleSheetsContractService googleSheetsContractService) {
        this.googleSheetsContractService = googleSheetsContractService;
    }

    /**
     * Obtiene todos los contratos desde Google Sheets.
     *
     * @return ResponseEntity con la lista de contratos o mensaje de error
     */
    @GetMapping
    public ResponseEntity<?> getAllContracts() {
        if (!googleSheetsContractService.isAvailable()) {
            return ResponseEntity.status(503)
                    .body("El servicio de Google Sheets no está configurado. Por favor, configure credentials.json primero.");
        }
        
        try {
            List<ContractDTO> contracts = googleSheetsContractService.getAllContracts();
            return ResponseEntity.ok(contracts);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error al leer datos de Google Sheets: " + e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(503)
                    .body(e.getMessage());
        }
    }

    /**
     * Endpoint para verificar la conexión con Google Sheets.
     *
     * @return ResponseEntity con mensaje de estado
     */
    @GetMapping("/status")
    public ResponseEntity<String> checkStatus() {
        if (!googleSheetsContractService.isAvailable()) {
            return ResponseEntity.status(503)
                    .body("El servicio de Google Sheets no está configurado. Por favor, configure credentials.json primero.");
        }
        
        try {
            // Intentar leer datos para verificar la conexión
            googleSheetsContractService.getAllContracts();
            return ResponseEntity.ok("Conexión con Google Sheets establecida correctamente");
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("Error al leer datos de Google Sheets: " + e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(503)
                    .body(e.getMessage());
        }
    }
}
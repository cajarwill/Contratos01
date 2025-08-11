package com.gestion.contratos.controller;

import com.gestion.contratos.service.GoogleSheetsContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la ejecución diaria de contratos desde Google Sheets
 */
@RestController
@RequestMapping("/api/contracts/execution")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen para desarrollo
public class ContractExecutionController {

    private final GoogleSheetsContractService googleSheetsContractService;

    /**
     * Obtiene la lista de hojas de contratos individuales disponibles
     * @return Lista de nombres de hojas de contratos
     */
    @GetMapping("/sheets")
    public ResponseEntity<?> getContractSheets() {
        try {
            List<String> contractSheets = googleSheetsContractService.getContractSheetNames();
            return ResponseEntity.ok(contractSheets);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener hojas de contratos: " + e.getMessage());
        }
    }

    /**
     * Obtiene los datos de ejecución diaria de un contrato específico
     * @param contractSuffix Los últimos 3 dígitos del contrato (ej: "042")
     * @return Datos de ejecución del contrato
     */
    @GetMapping("/{contractSuffix}")
    public ResponseEntity<?> getContractExecution(@PathVariable String contractSuffix) {
        try {
            List<List<Object>> executionData = googleSheetsContractService.getContractExecutionData(contractSuffix);
            return ResponseEntity.ok(Map.of(
                "contractSuffix", contractSuffix,
                "executionData", executionData,
                "totalRows", executionData.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener datos de ejecución del contrato " + contractSuffix + ": " + e.getMessage());
        }
    }

    /**
     * Obtiene datos de ejecución de todos los contratos
     * @return Mapa con datos de ejecución de todos los contratos
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllContractsExecution() {
        try {
            Map<String, List<List<Object>>> allExecutionData = googleSheetsContractService.getAllContractsExecutionData();
            return ResponseEntity.ok(Map.of(
                "totalContracts", allExecutionData.size(),
                "contractsData", allExecutionData
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener datos de ejecución de contratos: " + e.getMessage());
        }
    }

    /**
     * Obtiene la lista de contratos reales desde la hoja INDICE
     * @return Lista de contratos reales
     */
    @GetMapping("/real-contracts")
    public ResponseEntity<?> getRealContracts() {
        try {
            List<com.gestion.contratos.dto.ContractDTO> realContracts = googleSheetsContractService.getRealContractsFromIndice();
            return ResponseEntity.ok(Map.of(
                "totalContracts", realContracts.size(),
                "contracts", realContracts,
                "source", "INDICE",
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener contratos reales desde INDICE: " + e.getMessage());
        }
    }

    /**
     * Obtiene un resumen de la ejecución de todos los contratos
     * @return Resumen con estadísticas básicas de cada contrato
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getContractsExecutionSummary() {
        try {
            Map<String, List<List<Object>>> allExecutionData = googleSheetsContractService.getAllContractsExecutionData();
            
            // Crear resumen con estadísticas básicas
            Map<String, Object> summary = allExecutionData.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> Map.of(
                        "contractSuffix", entry.getKey(),
                        "totalRows", entry.getValue().size(),
                        "hasData", !entry.getValue().isEmpty(),
                        "lastUpdate", System.currentTimeMillis()
                    )
                ));
            
            return ResponseEntity.ok(Map.of(
                "totalContracts", allExecutionData.size(),
                "contractsSummary", summary,
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener resumen de ejecución de contratos: " + e.getMessage());
        }
    }
}
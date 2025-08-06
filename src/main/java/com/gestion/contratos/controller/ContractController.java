package com.gestion.contratos.controller;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.service.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de contratos
 */
@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen para desarrollo
public class ContractController {

    private final ContractService contractService;

    /**
     * Obtiene todos los contratos
     * @return Lista de contratos
     */
    @GetMapping
    public ResponseEntity<List<ContractDTO>> getAllContracts() {
        return ResponseEntity.ok(contractService.getAllContracts());
    }

    /**
     * Obtiene un contrato por su ID
     * @param id ID del contrato
     * @return Contrato encontrado o 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContractDTO> getContractById(@PathVariable Long id) {
        return contractService.getContractById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene contratos por estado
     * @param estado Estado del contrato (ACTIVO, FINALIZADO, CANCELADO)
     * @return Lista de contratos con el estado especificado
     */
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ContractDTO>> getContractsByEstado(@PathVariable String estado) {
        return ResponseEntity.ok(contractService.getContractsByEstado(estado));
    }

    /**
     * Crea un nuevo contrato
     * @param contractDTO Datos del contrato a crear
     * @return Contrato creado
     */
    @PostMapping
    public ResponseEntity<ContractDTO> createContract(@RequestBody ContractDTO contractDTO) {
        // Asegurarse de que es un nuevo contrato
        contractDTO.setId(null);
        ContractDTO savedContract = contractService.saveContract(contractDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedContract);
    }

    /**
     * Actualiza un contrato existente
     * @param id ID del contrato a actualizar
     * @param contractDTO Datos actualizados del contrato
     * @return Contrato actualizado o 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<ContractDTO> updateContract(@PathVariable Long id, @RequestBody ContractDTO contractDTO) {
        return contractService.getContractById(id)
                .map(existingContract -> {
                    contractDTO.setId(id);
                    return ResponseEntity.ok(contractService.saveContract(contractDTO));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
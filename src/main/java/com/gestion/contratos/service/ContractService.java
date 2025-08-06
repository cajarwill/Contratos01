package com.gestion.contratos.service;

import com.gestion.contratos.dto.ContractDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el servicio de contratos
 */
public interface ContractService {
    
    /**
     * Obtiene todos los contratos
     * @return Lista de contratos
     */
    List<ContractDTO> getAllContracts();
    
    /**
     * Busca un contrato por su ID
     * @param id ID del contrato
     * @return Contrato encontrado o vacío si no existe
     */
    Optional<ContractDTO> getContractById(Long id);
    
    /**
     * Busca contratos por estado
     * @param estado Estado del contrato (ACTIVO, FINALIZADO, CANCELADO)
     * @return Lista de contratos con el estado especificado
     */
    List<ContractDTO> getContractsByEstado(String estado);
    
    /**
     * Guarda un contrato (nuevo o actualización)
     * @param contractDTO Contrato a guardar
     * @return Contrato guardado
     */
    ContractDTO saveContract(ContractDTO contractDTO);
}
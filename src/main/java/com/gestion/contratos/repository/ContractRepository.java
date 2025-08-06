package com.gestion.contratos.repository;

import com.gestion.contratos.dto.ContractDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el repositorio de contratos
 */
public interface ContractRepository {
    
    /**
     * Obtiene todos los contratos
     * @return Lista de contratos
     */
    List<ContractDTO> findAll();
    
    /**
     * Busca un contrato por su ID
     * @param id ID del contrato
     * @return Contrato encontrado o vacío si no existe
     */
    Optional<ContractDTO> findById(Long id);
    
    /**
     * Busca contratos por estado
     * @param estado Estado del contrato (ACTIVO, FINALIZADO, CANCELADO)
     * @return Lista de contratos con el estado especificado
     */
    List<ContractDTO> findByEstado(String estado);
    
    /**
     * Guarda un contrato (nuevo o actualización)
     * @param contractDTO Contrato a guardar
     * @return Contrato guardado
     */
    ContractDTO save(ContractDTO contractDTO);
}
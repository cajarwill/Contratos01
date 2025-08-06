package com.gestion.contratos.service;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de contratos
 */
@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;

    @Override
    public List<ContractDTO> getAllContracts() {
        return contractRepository.findAll();
    }

    @Override
    public Optional<ContractDTO> getContractById(Long id) {
        return contractRepository.findById(id);
    }

    @Override
    public List<ContractDTO> getContractsByEstado(String estado) {
        return contractRepository.findByEstado(estado);
    }

    @Override
    public ContractDTO saveContract(ContractDTO contractDTO) {
        return contractRepository.save(contractDTO);
    }
}
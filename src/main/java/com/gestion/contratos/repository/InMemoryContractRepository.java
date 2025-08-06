package com.gestion.contratos.repository;

import com.gestion.contratos.dto.ContractDTO;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implementación en memoria del repositorio de contratos para el MVP
 */
@Repository
public class InMemoryContractRepository implements ContractRepository {

    private static final Map<Long, ContractDTO> contractsMap = new ConcurrentHashMap<>();
    private static long sequence = 1L;

    // Inicialización con datos de ejemplo
    static {
        // Contrato 1
        ContractDTO contract1 = ContractDTO.builder()
                .id(sequence++)
                .numero("CONT-2023-001")
                .nombre("Desarrollo Sistema ERP")
                .cliente("Empresa ABC")
                .responsable("Juan Pérez")
                .fechaInicio(LocalDate.of(2023, 1, 15))
                .fechaFin(LocalDate.of(2023, 12, 31))
                .presupuestoTotal(new BigDecimal("150000.00"))
                .presupuestoEjecutado(new BigDecimal("75000.00"))
                .estado("ACTIVO")
                .porcentajeEjecucion(50)
                .descripcion("Desarrollo e implementación de sistema ERP personalizado")
                .categoria("Desarrollo Software")
                .build();

        // Contrato 2
        ContractDTO contract2 = ContractDTO.builder()
                .id(sequence++)
                .numero("CONT-2023-002")
                .nombre("Mantenimiento Servidores")
                .cliente("Empresa XYZ")
                .responsable("Ana Gómez")
                .fechaInicio(LocalDate.of(2023, 3, 1))
                .fechaFin(LocalDate.of(2024, 2, 28))
                .presupuestoTotal(new BigDecimal("80000.00"))
                .presupuestoEjecutado(new BigDecimal("30000.00"))
                .estado("ACTIVO")
                .porcentajeEjecucion(38)
                .descripcion("Servicio de mantenimiento preventivo y correctivo de servidores")
                .categoria("Mantenimiento")
                .build();

        // Contrato 3
        ContractDTO contract3 = ContractDTO.builder()
                .id(sequence++)
                .numero("CONT-2022-010")
                .nombre("Consultoría Seguridad")
                .cliente("Banco Nacional")
                .responsable("Carlos Ruiz")
                .fechaInicio(LocalDate.of(2022, 6, 1))
                .fechaFin(LocalDate.of(2023, 5, 31))
                .presupuestoTotal(new BigDecimal("120000.00"))
                .presupuestoEjecutado(new BigDecimal("120000.00"))
                .estado("FINALIZADO")
                .porcentajeEjecucion(100)
                .descripcion("Consultoría en seguridad informática y protección de datos")
                .categoria("Consultoría")
                .build();

        // Contrato 4
        ContractDTO contract4 = ContractDTO.builder()
                .id(sequence++)
                .numero("CONT-2023-005")
                .nombre("Desarrollo Aplicación Móvil")
                .cliente("Startup Innovadora")
                .responsable("María López")
                .fechaInicio(LocalDate.of(2023, 4, 15))
                .fechaFin(LocalDate.of(2023, 10, 15))
                .presupuestoTotal(new BigDecimal("60000.00"))
                .presupuestoEjecutado(new BigDecimal("45000.00"))
                .estado("ACTIVO")
                .porcentajeEjecucion(75)
                .descripcion("Desarrollo de aplicación móvil para gestión de inventario")
                .categoria("Desarrollo Software")
                .build();

        // Contrato 5
        ContractDTO contract5 = ContractDTO.builder()
                .id(sequence++)
                .numero("CONT-2023-007")
                .nombre("Implementación CRM")
                .cliente("Distribuidora Regional")
                .responsable("Roberto Sánchez")
                .fechaInicio(LocalDate.of(2023, 2, 1))
                .fechaFin(LocalDate.of(2023, 8, 31))
                .presupuestoTotal(new BigDecimal("90000.00"))
                .presupuestoEjecutado(new BigDecimal("10000.00"))
                .estado("CANCELADO")
                .porcentajeEjecucion(11)
                .descripcion("Implementación de sistema CRM para gestión de clientes")
                .categoria("Implementación")
                .build();

        // Agregar contratos al mapa
        contractsMap.put(contract1.getId(), contract1);
        contractsMap.put(contract2.getId(), contract2);
        contractsMap.put(contract3.getId(), contract3);
        contractsMap.put(contract4.getId(), contract4);
        contractsMap.put(contract5.getId(), contract5);
    }

    @Override
    public List<ContractDTO> findAll() {
        return new ArrayList<>(contractsMap.values());
    }

    @Override
    public Optional<ContractDTO> findById(Long id) {
        return Optional.ofNullable(contractsMap.get(id));
    }

    @Override
    public List<ContractDTO> findByEstado(String estado) {
        return contractsMap.values().stream()
                .filter(contract -> contract.getEstado().equals(estado))
                .collect(Collectors.toList());
    }

    @Override
    public ContractDTO save(ContractDTO contractDTO) {
        if (contractDTO.getId() == null) {
            // Nuevo contrato
            contractDTO.setId(sequence++);
        }
        contractsMap.put(contractDTO.getId(), contractDTO);
        return contractDTO;
    }
}
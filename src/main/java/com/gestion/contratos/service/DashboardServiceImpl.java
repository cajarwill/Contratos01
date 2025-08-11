package com.gestion.contratos.service;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.dto.DashboardStatsDTO;
import com.gestion.contratos.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación del servicio del dashboard
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ContractRepository contractRepository;
    private final GoogleSheetsContractService googleSheetsContractService;
    
    // Días para considerar un contrato próximo a vencer
    private static final int DIAS_PROXIMOS_VENCIMIENTO = 30;

    @Override
    public DashboardStatsDTO getDashboardStats() {
        // Intentar obtener contratos reales desde la hoja INDICE
        List<ContractDTO> allContracts;
        boolean usingRealGoogleSheetsData = false;
        
        try {
            // Intentar obtener contratos enriquecidos desde CONTRATOS 2025 (INDICE + hojas individuales)
            if (googleSheetsContractService.isAvailable()) {
                allContracts = googleSheetsContractService.getRealContractsFromContratos2025();
                usingRealGoogleSheetsData = true;
                System.out.println("Dashboard usando contratos ENRIQUECIDOS desde CONTRATOS 2025 (" + allContracts.size() + " contratos)");
            } else {
                // Fallback a datos en memoria
                allContracts = contractRepository.findAll();
                System.out.println("Dashboard usando datos en memoria (Google Sheets no disponible)");
            }
        } catch (Exception e) {
            // Fallback a datos básicos de INDICE
            System.err.println("Error al obtener contratos enriquecidos, intentando datos básicos de INDICE: " + e.getMessage());
            try {
                allContracts = googleSheetsContractService.getRealContractsFromIndice();
                usingRealGoogleSheetsData = true;
                System.out.println("Dashboard usando contratos BÁSICOS desde INDICE (" + allContracts.size() + " contratos)");
            } catch (Exception e2) {
                // En caso de error total, usar datos en memoria como fallback final
                System.err.println("Error al obtener contratos de INDICE para Dashboard: " + e2.getMessage());
                allContracts = contractRepository.findAll();
                System.out.println("Dashboard usando datos en memoria (fallback final por error)");
            }
        }
        
        // Filtrar contratos por estado
        List<ContractDTO> contratosActivos = allContracts.stream()
                .filter(c -> "ACTIVO".equals(c.getEstado()))
                .collect(Collectors.toList());
                
        List<ContractDTO> contratosFinalizados = allContracts.stream()
                .filter(c -> "FINALIZADO".equals(c.getEstado()))
                .collect(Collectors.toList());
                
        List<ContractDTO> contratosCancelados = allContracts.stream()
                .filter(c -> "CANCELADO".equals(c.getEstado()))
                .collect(Collectors.toList());
        
        // Calcular estadísticas financieras
        BigDecimal presupuestoTotal = allContracts.stream()
                .map(ContractDTO::getPresupuestoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal presupuestoEjecutado = allContracts.stream()
                .map(ContractDTO::getPresupuestoEjecutado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        Double porcentajePresupuestoEjecutado = presupuestoTotal.compareTo(BigDecimal.ZERO) > 0 ?
                presupuestoEjecutado.divide(presupuestoTotal, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).doubleValue() : 0.0;
        
        // Calcular porcentaje de ejecución promedio
        Double porcentajeEjecucionPromedio = allContracts.stream()
                .mapToInt(ContractDTO::getPorcentajeEjecucion)
                .average()
                .orElse(0.0);
        
        // Distribución por categoría
        Map<String, Integer> contratosPorCategoria = allContracts.stream()
                .collect(Collectors.groupingBy(ContractDTO::getCategoria, Collectors.summingInt(c -> 1)));
        
        // Distribución por cliente
        Map<String, Integer> contratosPorCliente = allContracts.stream()
                .collect(Collectors.groupingBy(ContractDTO::getCliente, Collectors.summingInt(c -> 1)));
        
        // Contratos próximos a vencer
        LocalDate hoy = LocalDate.now();
        int contratosProximosAVencer = (int) contratosActivos.stream()
                .filter(c -> {
                    long diasRestantes = ChronoUnit.DAYS.between(hoy, c.getFechaFin());
                    return diasRestantes >= 0 && diasRestantes <= DIAS_PROXIMOS_VENCIMIENTO;
                })
                .count();
        
        // Construir y retornar el DTO con las estadísticas
        return DashboardStatsDTO.builder()
                .totalContratos(allContracts.size())
                .contratosActivos(contratosActivos.size())
                .contratosFinalizados(contratosFinalizados.size())
                .contratosCancelados(contratosCancelados.size())
                .presupuestoTotalAsignado(presupuestoTotal)
                .presupuestoTotalEjecutado(presupuestoEjecutado)
                .porcentajePresupuestoEjecutado(porcentajePresupuestoEjecutado)
                .porcentajeEjecucionPromedio(porcentajeEjecucionPromedio)
                .contratosPorCategoria(contratosPorCategoria)
                .contratosPorCliente(contratosPorCliente)
                .contratosProximosAVencer(contratosProximosAVencer)
                .build();
    }
}
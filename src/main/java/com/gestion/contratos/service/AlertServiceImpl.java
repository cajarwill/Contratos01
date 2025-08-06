package com.gestion.contratos.service;

import com.gestion.contratos.dto.AlertDTO;
import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementación del servicio de alertas
 */
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final ContractRepository contractRepository;
    
    // Lista en memoria para almacenar las alertas generadas
    private final List<AlertDTO> alertas = new CopyOnWriteArrayList<>();
    
    // Configuración de días para vencimiento (desde application.yml)
    @Value("${alertas.dias-vencimiento:30}")
    private int diasVencimiento;
    
    // Configuración de porcentaje bajo de presupuesto (desde application.yml)
    @Value("${alertas.porcentaje-presupuesto-bajo:20}")
    private int porcentajePresupuestoBajo;

    @Override
    public List<AlertDTO> getAllAlerts() {
        return new ArrayList<>(alertas);
    }

    @Override
    @Scheduled(fixedRate = 86400000) // Ejecutar cada 24 horas (en milisegundos)
    public void generateAlerts() {
        // Limpiar alertas anteriores
        alertas.clear();
        
        // Obtener todos los contratos activos
        List<ContractDTO> contratosActivos = contractRepository.findByEstado("ACTIVO");
        LocalDate hoy = LocalDate.now();
        long idAlerta = 1;
        
        for (ContractDTO contrato : contratosActivos) {
            // Verificar alertas de vencimiento
            if (contrato.getFechaFin() != null) {
                long diasRestantes = ChronoUnit.DAYS.between(hoy, contrato.getFechaFin());
                
                if (diasRestantes >= 0 && diasRestantes <= diasVencimiento) {
                    AlertDTO alerta = AlertDTO.builder()
                            .id(idAlerta++)
                            .tipo("VENCIMIENTO")
                            .mensaje("Contrato próximo a vencer en " + diasRestantes + " días")
                            .severidad(diasRestantes <= 7 ? "ALTA" : diasRestantes <= 15 ? "MEDIA" : "BAJA")
                            .fecha(hoy)
                            .contratoId(contrato.getId())
                            .numeroContrato(contrato.getNumero())
                            .nombreContrato(contrato.getNombre())
                            .fechaVencimiento(contrato.getFechaFin())
                            .diasRestantes((int) diasRestantes)
                            .build();
                    
                    alertas.add(alerta);
                }
            }
            
            // Verificar alertas de presupuesto bajo
            if (contrato.getPresupuestoTotal() != null && contrato.getPresupuestoEjecutado() != null 
                    && contrato.getPresupuestoTotal().compareTo(BigDecimal.ZERO) > 0) {
                
                BigDecimal presupuestoRestante = contrato.getPresupuestoTotal().subtract(contrato.getPresupuestoEjecutado());
                int porcentajeRestante = presupuestoRestante
                        .multiply(new BigDecimal("100"))
                        .divide(contrato.getPresupuestoTotal(), 2, BigDecimal.ROUND_HALF_UP)
                        .intValue();
                
                if (porcentajeRestante <= porcentajePresupuestoBajo) {
                    AlertDTO alerta = AlertDTO.builder()
                            .id(idAlerta++)
                            .tipo("PRESUPUESTO_BAJO")
                            .mensaje("Presupuesto restante bajo: " + porcentajeRestante + "%")
                            .severidad(porcentajeRestante <= 5 ? "ALTA" : porcentajeRestante <= 10 ? "MEDIA" : "BAJA")
                            .fecha(hoy)
                            .contratoId(contrato.getId())
                            .numeroContrato(contrato.getNumero())
                            .nombreContrato(contrato.getNombre())
                            .presupuestoRestante(presupuestoRestante)
                            .porcentajePresupuestoRestante(porcentajeRestante)
                            .build();
                    
                    alertas.add(alerta);
                }
            }
            
            // Verificar alertas de ejecución baja
            if (contrato.getPorcentajeEjecucion() != null) {
                // Calcular el tiempo transcurrido del contrato en porcentaje
                long diasTotales = ChronoUnit.DAYS.between(contrato.getFechaInicio(), contrato.getFechaFin());
                long diasTranscurridos = ChronoUnit.DAYS.between(contrato.getFechaInicio(), hoy);
                
                if (diasTotales > 0) {
                    int porcentajeTiempoTranscurrido = (int) (diasTranscurridos * 100 / diasTotales);
                    
                    // Si ha transcurrido más del 50% del tiempo pero la ejecución es menor al 30%
                    if (porcentajeTiempoTranscurrido >= 50 && contrato.getPorcentajeEjecucion() < 30) {
                        AlertDTO alerta = AlertDTO.builder()
                                .id(idAlerta++)
                                .tipo("EJECUCION_BAJA")
                                .mensaje("Ejecución baja: " + contrato.getPorcentajeEjecucion() + "% con " + 
                                        porcentajeTiempoTranscurrido + "% del tiempo transcurrido")
                                .severidad(porcentajeTiempoTranscurrido >= 75 ? "ALTA" : "MEDIA")
                                .fecha(hoy)
                                .contratoId(contrato.getId())
                                .numeroContrato(contrato.getNumero())
                                .nombreContrato(contrato.getNombre())
                                .porcentajeEjecucion(contrato.getPorcentajeEjecucion())
                                .build();
                        
                        alertas.add(alerta);
                    }
                }
            }
        }
    }
}
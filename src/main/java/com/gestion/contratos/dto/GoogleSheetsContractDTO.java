package com.gestion.contratos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para mapear los datos de contratos desde Google Sheets.
 * Esta clase facilita la conversión entre los datos de la hoja de cálculo
 * y los objetos utilizados en la aplicación.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoogleSheetsContractDTO {
    
    private Long id;
    private String numero;
    private String nombre;
    private String cliente;
    private String responsable;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal presupuestoTotal;
    private BigDecimal presupuestoEjecutado;
    private String estado;
    private Integer porcentajeEjecucion;
    private String descripcion;
    private String categoria;
    
    /**
     * Convierte este DTO a un ContractDTO estándar de la aplicación.
     * 
     * @return ContractDTO con los datos de este objeto
     */
    public ContractDTO toContractDTO() {
        return ContractDTO.builder()
                .id(this.id)
                .numero(this.numero)
                .nombre(this.nombre)
                .cliente(this.cliente)
                .responsable(this.responsable)
                .fechaInicio(this.fechaInicio)
                .fechaFin(this.fechaFin)
                .presupuestoTotal(this.presupuestoTotal)
                .presupuestoEjecutado(this.presupuestoEjecutado)
                .estado(this.estado)
                .porcentajeEjecucion(this.porcentajeEjecucion)
                .descripcion(this.descripcion)
                .categoria(this.categoria)
                .build();
    }
    
    /**
     * Crea un GoogleSheetsContractDTO a partir de un ContractDTO estándar.
     * 
     * @param contractDTO El DTO de contrato estándar
     * @return Un nuevo GoogleSheetsContractDTO con los datos del ContractDTO
     */
    public static GoogleSheetsContractDTO fromContractDTO(ContractDTO contractDTO) {
        return GoogleSheetsContractDTO.builder()
                .id(contractDTO.getId())
                .numero(contractDTO.getNumero())
                .nombre(contractDTO.getNombre())
                .cliente(contractDTO.getCliente())
                .responsable(contractDTO.getResponsable())
                .fechaInicio(contractDTO.getFechaInicio())
                .fechaFin(contractDTO.getFechaFin())
                .presupuestoTotal(contractDTO.getPresupuestoTotal())
                .presupuestoEjecutado(contractDTO.getPresupuestoEjecutado())
                .estado(contractDTO.getEstado())
                .porcentajeEjecucion(contractDTO.getPorcentajeEjecucion())
                .descripcion(contractDTO.getDescripcion())
                .categoria(contractDTO.getCategoria())
                .build();
    }
}
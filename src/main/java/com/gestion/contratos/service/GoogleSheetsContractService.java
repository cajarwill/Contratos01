package com.gestion.contratos.service;

import com.gestion.contratos.dto.ContractDTO;
import com.gestion.contratos.dto.GoogleSheetsContractDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para interactuar con los datos de contratos en Google Sheets.
 */
@Service
public class GoogleSheetsContractService {

    private final GoogleSheetsService googleSheetsService;
    private static final String CONTRATOS_SHEET_NAME = "Contratos";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    public GoogleSheetsContractService(GoogleSheetsService googleSheetsService) {
        this.googleSheetsService = googleSheetsService;
    }

    /**
     * Verifica si el servicio de Google Sheets está disponible.
     *
     * @return true si el servicio está disponible, false en caso contrario
     */
    public boolean isAvailable() {
        return googleSheetsService.isAvailable();
    }

    /**
     * Obtiene todos los contratos desde Google Sheets.
     *
     * @return Lista de contratos
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<ContractDTO> getAllContracts() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        List<List<Object>> values = googleSheetsService.readSheet(CONTRATOS_SHEET_NAME);
        return parseContractsFromSheet(values);
    }

    /**
     * Parsea los datos de la hoja de cálculo a objetos ContractDTO.
     *
     * @param values Los valores de la hoja de cálculo
     * @return Lista de contratos
     */
    private List<ContractDTO> parseContractsFromSheet(List<List<Object>> values) {
        List<ContractDTO> contracts = new ArrayList<>();

        // Verificar si hay datos
        if (values == null || values.isEmpty()) {
            return contracts;
        }

        // Omitir la primera fila (encabezados)
        for (int i = 1; i < values.size(); i++) {
            List<Object> row = values.get(i);
            if (row.size() < 13) { // Asegurarse de que la fila tiene suficientes columnas
                continue;
            }

            try {
                GoogleSheetsContractDTO contractDTO = GoogleSheetsContractDTO.builder()
                        .id(Long.valueOf(String.valueOf(row.get(0))))
                        .numero(String.valueOf(row.get(1)))
                        .nombre(String.valueOf(row.get(2)))
                        .cliente(String.valueOf(row.get(3)))
                        .responsable(String.valueOf(row.get(4)))
                        .fechaInicio(parseDate(String.valueOf(row.get(5))))
                        .fechaFin(parseDate(String.valueOf(row.get(6))))
                        .presupuestoTotal(parseBigDecimal(String.valueOf(row.get(7))))
                        .presupuestoEjecutado(parseBigDecimal(String.valueOf(row.get(8))))
                        .estado(String.valueOf(row.get(9)))
                        .porcentajeEjecucion(parseInteger(String.valueOf(row.get(10))))
                        .descripcion(String.valueOf(row.get(11)))
                        .categoria(String.valueOf(row.get(12)))
                        .build();

                contracts.add(contractDTO.toContractDTO());
            } catch (Exception e) {
                // Log error and continue with next row
                System.err.println("Error parsing row " + i + ": " + e.getMessage());
            }
        }

        return contracts;
    }

    /**
     * Parsea una cadena a LocalDate.
     *
     * @param dateStr La cadena de fecha
     * @return LocalDate
     */
    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            // Fallback to default date if parsing fails
            return LocalDate.now();
        }
    }

    /**
     * Parsea una cadena a BigDecimal.
     *
     * @param valueStr La cadena de valor
     * @return BigDecimal
     */
    private BigDecimal parseBigDecimal(String valueStr) {
        try {
            // Eliminar caracteres no numéricos excepto punto decimal
            String cleanValue = valueStr.replaceAll("[^\\d.]|\\.$", "");
            return new BigDecimal(cleanValue);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Parsea una cadena a Integer.
     *
     * @param valueStr La cadena de valor
     * @return Integer
     */
    private Integer parseInteger(String valueStr) {
        try {
            // Eliminar caracteres no numéricos
            String cleanValue = valueStr.replaceAll("[^\\d]", "");
            return Integer.parseInt(cleanValue);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
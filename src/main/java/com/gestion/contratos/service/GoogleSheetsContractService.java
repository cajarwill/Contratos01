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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio para interactuar con los datos de contratos en Google Sheets.
 */
@Service
public class GoogleSheetsContractService {

    private final GoogleSheetsService googleSheetsService;
    private static final String CONTRATOS_SHEET_NAME = "'CONTRATOS 2025'!A:Z";
    private static final String INDICE_SHEET_NAME = "INDICE";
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
        
        // Obtener la lista de hojas disponibles
        List<String> availableSheets;
        try {
            availableSheets = googleSheetsService.getSheetNames();
            System.out.println("Hojas disponibles en el documento: " + availableSheets);
        } catch (IOException e) {
            throw new IOException("No se pudo obtener la lista de hojas: " + e.getMessage(), e);
        }
        
        // Buscar la hoja "INDICE" específicamente
        String targetSheetName = null;
        for (String sheetName : availableSheets) {
            if (sheetName.equalsIgnoreCase("INDICE")) {
                targetSheetName = sheetName;
                break;
            }
        }
        
        // Si no encontramos la hoja INDICE, mostrar error específico
        if (targetSheetName == null) {
            throw new IOException("No se encontró la hoja 'INDICE' en el documento. Hojas disponibles: " + availableSheets);
        }
        
        // Intentar leer la hoja encontrada
        System.out.println("Intentando leer la hoja: " + targetSheetName);
        List<List<Object>> values;
        try {
            // Usar formato correcto con comillas si el nombre contiene espacios
            String formattedSheetName = targetSheetName.contains(" ") ? 
                "'" + targetSheetName + "'" : targetSheetName;
            values = googleSheetsService.readSheet(formattedSheetName);
        } catch (IOException e) {
            throw new IOException("Error al leer la hoja '" + targetSheetName + "': " + e.getMessage(), e);
        }
        
        return parseContractsFromSheet(values);
    }

    /**
     * Obtiene los datos del Dashboard desde la hoja INDICE del documento CONTRATOS 2025.
     *
     * @return Lista de datos sin procesar de la hoja INDICE
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<List<Object>> getDashboardDataFromIndice() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        // Obtener la lista de hojas disponibles
        List<String> availableSheets;
        try {
            availableSheets = googleSheetsService.getSheetNames();
            System.out.println("Hojas disponibles en CONTRATOS 2025: " + availableSheets);
        } catch (IOException e) {
            throw new IOException("No se pudo obtener la lista de hojas: " + e.getMessage(), e);
        }
        
        // Buscar la hoja "INDICE" específicamente
        String targetSheetName = null;
        for (String sheetName : availableSheets) {
            if (sheetName.equalsIgnoreCase("INDICE")) {
                targetSheetName = sheetName;
                break;
            }
        }
        
        // Si no encontramos la hoja INDICE, mostrar error específico
        if (targetSheetName == null) {
            throw new IOException("No se encontró la hoja 'INDICE' en el documento CONTRATOS 2025. Hojas disponibles: " + availableSheets);
        }
        
        // Intentar leer la hoja INDICE
        System.out.println("Leyendo datos del Dashboard desde la hoja INDICE de CONTRATOS 2025: " + targetSheetName);
        List<List<Object>> values;
        try {
            values = googleSheetsService.readSheet(targetSheetName);
        } catch (IOException e) {
            throw new IOException("Error al leer la hoja INDICE '" + targetSheetName + "': " + e.getMessage(), e);
        }
        
        return values;
    }

    /**
     * Obtiene la lista de hojas de contratos individuales (que terminan con 3 dígitos).
     *
     * @return Lista de nombres de hojas de contratos individuales
     * @throws IOException Si hay un error al obtener la lista de hojas
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<String> getContractSheetNames() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        List<String> allSheets = googleSheetsService.getSheetNames();
        System.out.println("Todas las hojas disponibles: " + allSheets);
        
        // Filtrar hojas que terminen con 3 dígitos (representan contratos individuales)
        List<String> contractSheets = allSheets.stream()
                .filter(sheetName -> {
                    // Buscar hojas que terminen con 3 dígitos
                    return sheetName.matches(".*\\d{3}$");
                })
                .collect(Collectors.toList());
        
        System.out.println("Hojas de contratos encontradas: " + contractSheets);
        return contractSheets;
    }

    /**
     * Obtiene los datos de ejecución diaria de un contrato específico.
     *
     * @param contractSuffix Los últimos 3 dígitos del contrato (ej: "042")
     * @return Lista de datos de ejecución del contrato
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<List<Object>> getContractExecutionData(String contractSuffix) throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        // Buscar la hoja que termine con el sufijo del contrato
        List<String> contractSheets = getContractSheetNames();
        String targetSheetName = null;
        
        for (String sheetName : contractSheets) {
            if (sheetName.endsWith(contractSuffix)) {
                targetSheetName = sheetName;
                break;
            }
        }
        
        if (targetSheetName == null) {
            throw new IOException("No se encontró la hoja para el contrato con sufijo '" + contractSuffix + 
                "'. Hojas disponibles: " + contractSheets);
        }
        
        // Leer los datos de la hoja del contrato
        System.out.println("Leyendo datos de ejecución del contrato desde la hoja: " + targetSheetName);
        List<List<Object>> values;
        try {
            // Usar formato correcto con comillas si el nombre contiene espacios
            String formattedSheetName = targetSheetName.contains(" ") ? 
                "'" + targetSheetName + "'" : targetSheetName;
            values = googleSheetsService.readSheet(formattedSheetName);
        } catch (IOException e) {
            throw new IOException("Error al leer la hoja del contrato '" + targetSheetName + "': " + e.getMessage(), e);
        }
        
        return values;
    }

    /**
     * Obtiene datos de ejecución de todos los contratos.
     *
     * @return Mapa con sufijo del contrato como clave y datos de ejecución como valor
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public Map<String, List<List<Object>>> getAllContractsExecutionData() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        List<String> contractSheets = getContractSheetNames();
        Map<String, List<List<Object>>> executionData = new HashMap<>();
        
        for (String sheetName : contractSheets) {
            try {
                // Extraer el sufijo (últimos 3 dígitos)
                String suffix = sheetName.replaceAll(".*?(\\d{3})$", "$1");
                
                // Leer datos de la hoja
                String formattedSheetName = sheetName.contains(" ") ? 
                    "'" + sheetName + "'" : sheetName;
                List<List<Object>> data = googleSheetsService.readSheet(formattedSheetName);
                
                executionData.put(suffix, data);
                System.out.println("Datos cargados para contrato " + suffix + ": " + 
                    (data != null ? data.size() : 0) + " filas");
                
            } catch (IOException e) {
                System.err.println("Error al leer hoja '" + sheetName + "': " + e.getMessage());
                // Continuar con la siguiente hoja en caso de error
            }
        }
        
        return executionData;
    }

    /**
     * Obtiene contratos combinando datos de INDICE con datos detallados de hojas individuales.
     *
     * @return Lista de contratos con datos completos desde CONTRATOS 2025
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<ContractDTO> getRealContractsFromContratos2025() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        // Obtener datos básicos de la hoja INDICE
        List<List<Object>> indiceData = getDashboardDataFromIndice();
        
        if (indiceData == null || indiceData.isEmpty()) {
            System.out.println("No hay datos en la hoja INDICE de CONTRATOS 2025");
            return new ArrayList<>();
        }
        
        System.out.println("Analizando estructura de la hoja INDICE de CONTRATOS 2025:");
        System.out.println("Total de filas en INDICE: " + indiceData.size());
        
        // Mostrar las primeras filas para análisis
        for (int i = 0; i < Math.min(3, indiceData.size()); i++) {
            List<Object> row = indiceData.get(i);
            System.out.println("Fila " + i + ": " + row);
        }
        
        // Obtener contratos básicos desde INDICE
        List<ContractDTO> contracts = parseRealContractsFromIndice(indiceData);
        
        // Enriquecer cada contrato con datos detallados de su hoja individual
        for (ContractDTO contract : contracts) {
            try {
                String contractSuffix = extractContractSuffix(contract.getNumero());
                System.out.println("Enriqueciendo contrato " + contract.getNumero() + " con datos de la hoja " + contractSuffix);
                
                // Obtener datos detallados de la hoja individual del contrato
                List<List<Object>> detailData = getContractExecutionData(contractSuffix);
                
                // Enriquecer el contrato con datos adicionales
                enrichContractWithDetailData(contract, detailData);
                
            } catch (Exception e) {
                System.err.println("Error enriqueciendo contrato " + contract.getNumero() + ": " + e.getMessage());
                // Continuar con el siguiente contrato
            }
        }
        
        return contracts;
    }

    /**
     * Parsea los datos de la hoja INDICE para obtener contratos básicos.
     *
     * @return Lista de contratos básicos desde la hoja INDICE
     * @throws IOException Si hay un error al leer los datos
     * @throws IllegalStateException Si el servicio de Google Sheets no está disponible
     */
    public List<ContractDTO> getRealContractsFromIndice() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("El servicio de Google Sheets no está disponible. Por favor, configure credentials.json primero.");
        }
        
        // Obtener datos raw de la hoja INDICE
        List<List<Object>> indiceData = getDashboardDataFromIndice();
        
        if (indiceData == null || indiceData.isEmpty()) {
            System.out.println("No hay datos en la hoja INDICE de CONTRATOS 2025");
            return new ArrayList<>();
        }
        
        System.out.println("Analizando estructura de la hoja INDICE de CONTRATOS 2025:");
        System.out.println("Total de filas en INDICE: " + indiceData.size());
        
        // Mostrar las primeras filas para análisis
        for (int i = 0; i < Math.min(5, indiceData.size()); i++) {
            List<Object> row = indiceData.get(i);
            System.out.println("Fila " + i + ": " + row);
        }
        
        return parseRealContractsFromIndice(indiceData);
    }

    /**
     * Extrae el sufijo de 3 dígitos del número del contrato.
     */
    private String extractContractSuffix(String contractNumber) {
        if (contractNumber == null || contractNumber.trim().isEmpty()) {
            return "000";
        }
        
        // Buscar números en el string del contrato
        String cleanNumber = contractNumber.replaceAll("\\D", "");
        
        if (cleanNumber.length() >= 3) {
            // Si encontramos números, tomar los últimos 3 dígitos
            return cleanNumber.substring(cleanNumber.length() - 3);
        }
        
        // Si no hay suficientes números, generar desde hash
        return String.format("%03d", Math.abs(contractNumber.hashCode()) % 1000);
    }

    /**
     * Enriquece un contrato con datos detallados de su hoja individual.
     */
    private void enrichContractWithDetailData(ContractDTO contract, List<List<Object>> detailData) {
        if (detailData == null || detailData.isEmpty()) {
            return;
        }
        
        try {
            // Buscar información específica en la hoja del contrato individual
            // Aquí puedes implementar la lógica específica según la estructura de las hojas individuales
            
            // Por ejemplo, buscar fechas de inicio y fin, presupuesto ejecutado, etc.
            for (int i = 0; i < Math.min(10, detailData.size()); i++) {
                List<Object> row = detailData.get(i);
                if (row.isEmpty()) continue;
                
                // Buscar patrones específicos en las filas
                String firstColumn = String.valueOf(row.get(0)).toLowerCase();
                
                if (firstColumn.contains("fecha") && firstColumn.contains("inicio") && row.size() > 1) {
                    String fechaStr = String.valueOf(row.get(1));
                    LocalDate fecha = parseDate(fechaStr);
                    if (fecha != null) {
                        contract.setFechaInicio(fecha);
                        System.out.println("Fecha inicio actualizada: " + fecha);
                    }
                }
                
                if (firstColumn.contains("fecha") && (firstColumn.contains("fin") || firstColumn.contains("final")) && row.size() > 1) {
                    String fechaStr = String.valueOf(row.get(1));
                    LocalDate fecha = parseDate(fechaStr);
                    if (fecha != null) {
                        contract.setFechaFin(fecha);
                        System.out.println("Fecha fin actualizada: " + fecha);
                    }
                }
                
                if (firstColumn.contains("ejecutado") && row.size() > 1) {
                    String valorStr = String.valueOf(row.get(1));
                    BigDecimal valor = parseBigDecimal(valorStr);
                    if (valor.compareTo(BigDecimal.ZERO) > 0) {
                        contract.setPresupuestoEjecutado(valor);
                        System.out.println("Presupuesto ejecutado actualizado: " + valor);
                    }
                }
                
                if (firstColumn.contains("total") && firstColumn.contains("presupuesto") && row.size() > 1) {
                    String valorStr = String.valueOf(row.get(1));
                    BigDecimal valor = parseBigDecimal(valorStr);
                    if (valor.compareTo(BigDecimal.ZERO) > 0) {
                        contract.setPresupuestoTotal(valor);
                        System.out.println("Presupuesto total actualizado: " + valor);
                    }
                }
            }
            
            // Calcular porcentaje de ejecución si tenemos ambos valores
            if (contract.getPresupuestoTotal() != null && contract.getPresupuestoEjecutado() != null &&
                contract.getPresupuestoTotal().compareTo(BigDecimal.ZERO) > 0) {
                    
                BigDecimal percentage = contract.getPresupuestoEjecutado()
                    .divide(contract.getPresupuestoTotal(), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
                    
                contract.setPorcentajeEjecucion(percentage.intValue());
                System.out.println("Porcentaje ejecución calculado: " + percentage.intValue() + "%");
            }
            
        } catch (Exception e) {
            System.err.println("Error enriqueciendo contrato con datos detallados: " + e.getMessage());
        }
    }


    /**
     * Parsea los datos de la hoja INDICE a objetos ContractDTO reales.
     *
     * @param indiceData Los datos raw de la hoja INDICE
     * @return Lista de contratos reales
     */
    private List<ContractDTO> parseRealContractsFromIndice(List<List<Object>> indiceData) {
        List<ContractDTO> contracts = new ArrayList<>();
        
        if (indiceData == null || indiceData.isEmpty()) {
            return contracts;
        }
        
        try {
            // Analizar la estructura para encontrar los datos de contratos
            // Asumiendo que la primera fila contiene headers
            List<Object> headers = indiceData.get(0);
            System.out.println("Headers encontrados: " + headers);
            
            // Buscar las columnas relevantes
            Map<String, Integer> columnIndexes = findColumnIndexes(headers);
            System.out.println("Índices de columnas: " + columnIndexes);
            
            // Procesar las filas de datos (saltando la fila de headers)
            for (int i = 1; i < indiceData.size(); i++) {
                List<Object> row = indiceData.get(i);
                
                if (row.isEmpty()) {
                    continue; // Saltar filas vacías
                }
                
                try {
                    ContractDTO contract = parseContractRowFromIndice(row, columnIndexes, i);
                    if (contract != null) {
                        contracts.add(contract);
                    }
                } catch (Exception e) {
                    System.err.println("Error procesando fila " + i + ": " + e.getMessage());
                    System.err.println("Datos de la fila: " + row);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error general procesando datos de INDICE: " + e.getMessage());
        }
        
        System.out.println("Total de contratos reales encontrados: " + contracts.size());
        return contracts;
    }

    /**
     * Encuentra los índices de las columnas relevantes en los headers.
     */
    private Map<String, Integer> findColumnIndexes(List<Object> headers) {
        Map<String, Integer> indexes = new HashMap<>();
        
        for (int i = 0; i < headers.size(); i++) {
            String header = String.valueOf(headers.get(i)).toLowerCase().trim();
            
            // Mapear diferentes posibles nombres de columnas
            if (header.contains("numero") || header.contains("número") || header.contains("no.")) {
                indexes.put("numero", i);
            } else if (header.contains("nombre") || header.contains("descripcion") || header.contains("descripción")) {
                indexes.put("nombre", i);
            } else if (header.contains("cliente") || header.contains("proveedor") || header.contains("empresa")) {
                indexes.put("cliente", i);
            } else if (header.contains("responsable") || header.contains("supervisor")) {
                indexes.put("responsable", i);
            } else if (header.contains("inicio")) {
                indexes.put("fechaInicio", i);
            } else if (header.contains("fin") || header.contains("vencimiento") || header.contains("termino")) {
                indexes.put("fechaFin", i);
            } else if (header.contains("presupuesto") && header.contains("total")) {
                indexes.put("presupuestoTotal", i);
            } else if (header.contains("ejecutado") || header.contains("gastado")) {
                indexes.put("presupuestoEjecutado", i);
            } else if (header.contains("estado")) {
                indexes.put("estado", i);
            } else if (header.contains("categoria") || header.contains("categoría") || header.contains("tipo")) {
                indexes.put("categoria", i);
            } else if (header.contains("porcentaje") || header.contains("%")) {
                indexes.put("porcentajeEjecucion", i);
            }
        }
        
        return indexes;
    }

    /**
     * Parsea una fila individual de datos del INDICE a un ContractDTO.
     */
    private ContractDTO parseContractRowFromIndice(List<Object> row, Map<String, Integer> columnIndexes, int rowNumber) {
        try {
            // Extraer datos usando los índices encontrados
            String numero = getColumnValue(row, columnIndexes.get("numero"));
            String nombre = getColumnValue(row, columnIndexes.get("nombre"));
            
            // Si no tenemos al menos número o nombre, saltar esta fila
            if ((numero == null || numero.trim().isEmpty()) && (nombre == null || nombre.trim().isEmpty())) {
                return null;
            }
            
            // Generar ID único basado en el número de fila
            Long id = (long) rowNumber;
            
            // Si no hay número, generar uno basado en la fila
            if (numero == null || numero.trim().isEmpty()) {
                numero = "CT-2025-" + String.format("%03d", rowNumber);
            }
            
            // Si no hay nombre, usar un nombre por defecto
            if (nombre == null || nombre.trim().isEmpty()) {
                nombre = "Contrato " + rowNumber;
            }
            
            ContractDTO contract = ContractDTO.builder()
                    .id(id)
                    .numero(numero)
                    .nombre(nombre)
                    .cliente(getColumnValue(row, columnIndexes.get("cliente"), "Cliente " + rowNumber))
                    .responsable(getColumnValue(row, columnIndexes.get("responsable"), "Responsable " + rowNumber))
                    .fechaInicio(parseDate(getColumnValue(row, columnIndexes.get("fechaInicio"))))
                    .fechaFin(parseDate(getColumnValue(row, columnIndexes.get("fechaFin"))))
                    .presupuestoTotal(parseBigDecimal(getColumnValue(row, columnIndexes.get("presupuestoTotal"))))
                    .presupuestoEjecutado(parseBigDecimal(getColumnValue(row, columnIndexes.get("presupuestoEjecutado"))))
                    .estado(getColumnValue(row, columnIndexes.get("estado"), "ACTIVO"))
                    .categoria(getColumnValue(row, columnIndexes.get("categoria"), "General"))
                    .porcentajeEjecucion(parseInteger(getColumnValue(row, columnIndexes.get("porcentajeEjecucion"))))
                    .descripcion("Contrato " + numero)
                    .build();
            
            System.out.println("Contrato parseado: " + contract.getNumero() + " - " + contract.getNombre());
            return contract;
            
        } catch (Exception e) {
            System.err.println("Error parseando fila " + rowNumber + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene el valor de una columna con manejo seguro de índices.
     */
    private String getColumnValue(List<Object> row, Integer columnIndex) {
        return getColumnValue(row, columnIndex, null);
    }

    /**
     * Obtiene el valor de una columna con valor por defecto.
     */
    private String getColumnValue(List<Object> row, Integer columnIndex, String defaultValue) {
        if (columnIndex == null || columnIndex >= row.size() || columnIndex < 0) {
            return defaultValue;
        }
        
        Object value = row.get(columnIndex);
        if (value == null) {
            return defaultValue;
        }
        
        String stringValue = String.valueOf(value).trim();
        return stringValue.isEmpty() ? defaultValue : stringValue;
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
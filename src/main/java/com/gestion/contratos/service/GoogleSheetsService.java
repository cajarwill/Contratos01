package com.gestion.contratos.service;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.Sheet;
import com.gestion.contratos.config.GoogleSheetsConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * Service for interacting with Google Sheets API.
 */
@Service
public class GoogleSheetsService {

    private final Sheets sheetsService;
    private final String spreadsheetId;

    @Autowired
    public GoogleSheetsService(@Autowired(required = false) Sheets sheetsService, GoogleSheetsConfig googleSheetsConfig) {
        this.sheetsService = sheetsService;
        this.spreadsheetId = googleSheetsConfig.getSpreadsheetId();
    }
    
    /**
     * Checks if the Google Sheets service is available.
     *
     * @return true if the service is configured and available, false otherwise
     */
    public boolean isAvailable() {
        return sheetsService != null;
    }

    /**
     * Reads data from a specified range in the Google Sheet.
     *
     * @param range The A1 notation of the range to read (e.g., "Sheet1!A1:D10")
     * @return List of rows, where each row is a list of cell values
     * @throws IOException If the API request fails
     * @throws IllegalStateException If the Google Sheets service is not available
     */
    public List<List<Object>> readRange(String range) throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("Google Sheets service is not available. Please configure credentials.json first.");
        }
        
        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();
        return response.getValues();
    }

    /**
     * Reads all data from a specified sheet.
     *
     * @param sheetName The name of the sheet to read
     * @return List of rows, where each row is a list of cell values
     * @throws IOException If the API request fails
     * @throws IllegalStateException If the Google Sheets service is not available
     */
    public List<List<Object>> readSheet(String sheetName) throws IOException, IllegalStateException {
        return readRange(sheetName);
    }

    /**
     * Gets the spreadsheet ID being used.
     *
     * @return The spreadsheet ID
     */
    public String getSpreadsheetId() {
        return spreadsheetId;
    }

    /**
     * Gets the list of sheet names in the spreadsheet.
     *
     * @return List of sheet names
     * @throws IOException If the API request fails
     * @throws IllegalStateException If the Google Sheets service is not available
     */
    public List<String> getSheetNames() throws IOException, IllegalStateException {
        if (!isAvailable()) {
            throw new IllegalStateException("Google Sheets service is not available. Please configure credentials.json first.");
        }
        
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();
        
        return spreadsheet.getSheets().stream()
                .map(Sheet::getProperties)
                .map(properties -> properties.getTitle())
                .collect(java.util.stream.Collectors.toList());
    }
}
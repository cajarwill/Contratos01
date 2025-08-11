package com.gestion.contratos.controller;

import com.gestion.contratos.service.GoogleSheetsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * Controller for accessing Google Sheets data.
 */
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/sheets")
@CrossOrigin
public class GoogleSheetsController {

    private final GoogleSheetsService googleSheetsService;

    @Autowired
    public GoogleSheetsController(GoogleSheetsService googleSheetsService) {
        this.googleSheetsService = googleSheetsService;
    }

    /**
     * Get all data from a specific sheet.
     *
     * @param sheetName The name of the sheet to read
     * @return ResponseEntity containing the sheet data
     */
    @GetMapping("/{sheetName}")
    public ResponseEntity<List<List<Object>>> getSheetData(@PathVariable String sheetName) {
        try {
            List<List<Object>> data = googleSheetsService.readSheet(sheetName);
            return ResponseEntity.ok(data);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get data from a specific range in a sheet.
     *
     * @param range The A1 notation of the range to read (e.g., "Sheet1!A1:D10")
     * @return ResponseEntity containing the range data
     */
    @GetMapping("/range/{range}")
    public ResponseEntity<List<List<Object>>> getRangeData(@PathVariable String range) {
        try {
            List<List<Object>> data = googleSheetsService.readRange(range);
            return ResponseEntity.ok(data);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get the spreadsheet ID being used.
     *
     * @return ResponseEntity containing the spreadsheet ID
     */
    @GetMapping("/id")
    public ResponseEntity<String> getSpreadsheetId() {
        return ResponseEntity.ok(googleSheetsService.getSpreadsheetId());
    }
}
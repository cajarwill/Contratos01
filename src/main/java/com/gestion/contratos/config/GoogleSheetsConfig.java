package com.gestion.contratos.config;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

@Configuration
public class GoogleSheetsConfig {

    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    private static final String APPLICATION_NAME = "Contratos Google Sheets Integration";
    private static final List<String> SCOPES = Collections.singletonList(SheetsScopes.SPREADSHEETS);
    private static final String CREDENTIALS_FILE_PATH = "/credentials/credentials.json";

    @Value("${google.sheets.id:1p5CqNwDriiOOFWBxX9IvZzmHcNWBwCoYRWNhxM_XjKQ}")
    private String spreadsheetId;

    private GoogleCredentials getCredentials() throws IOException {
        InputStream in = GoogleSheetsConfig.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) {
            throw new IOException("Resource not found: " + CREDENTIALS_FILE_PATH);
        }
        return GoogleCredentials.fromStream(in).createScoped(SCOPES);
    }

    @Bean
    public Sheets sheetsService() {
        try {
            final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
            GoogleCredentials credentials = getCredentials();
            HttpCredentialsAdapter adapter = new HttpCredentialsAdapter(credentials);

            return new Sheets.Builder(httpTransport, JSON_FACTORY, adapter)
                    .setApplicationName(APPLICATION_NAME)
                    .build();
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("Error initializing Google Sheets service: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public String getSpreadsheetId() {
        return spreadsheetId;
    }
}
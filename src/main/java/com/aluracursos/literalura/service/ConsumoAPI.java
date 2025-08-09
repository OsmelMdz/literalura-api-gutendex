package com.aluracursos.literalura.service;
import com.aluracursos.literalura.config.GutendexConfiguration;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ConsumoAPI {
    private final GutendexConfiguration gutendexConfiguration;

    public ConsumoAPI(GutendexConfiguration gutendexConfiguration) {
        this.gutendexConfiguration = gutendexConfiguration;
    }

    private String construirUrl(String parametros) {
        return gutendexConfiguration.getUrlBase() + parametros;
    }

    public String obtenerDatosPorTitulo(String titulo) {
        String parametros = "?search=" + titulo.replace(" ", "+");
        return obtenerDatosAPI(parametros);
    }

    public String obtenerDatosAPI(String parametros) {
        String url = construirUrl(parametros);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al consumir la API", e);
        }
    }
}

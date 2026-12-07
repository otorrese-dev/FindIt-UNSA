package finditunsa.servicios;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.UUID;

/**
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Almacenamiento de Imágenes en Supabase Storage
 */
public class SupabaseStorageService {

    private static final String SUPABASE_URL = "https://ajequbkedaqbeblwrtrr.supabase.co";
    private static final String SUPABASE_ANON_KEY = "sb_publishable_ReYa9spgypnXID4murtCnQ_x2j7M5ou";
    private static final String BUCKET_NAME = "imagenes-reportes";

    public String subirImagen(File archivo) throws Exception {
        if (archivo == null) return null;

        // Generar un nombre único para evitar sobreescribir imágenes
        String nombreOriginal = archivo.getName();
        String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
        String nombreArchivo = UUID.randomUUID().toString() + extension;

        // Endpoint de Supabase Storage para subir un objeto
        String endpoint = SUPABASE_URL + "/storage/v1/object/" + BUCKET_NAME + "/" + nombreArchivo;

        // Obtener el tipo MIME de la imagen
        String mimeType = Files.probeContentType(archivo.toPath());
        if (mimeType == null) mimeType = "image/jpeg";

        // Crear petición HTTP POST
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                .header("Content-Type", mimeType)
                .POST(HttpRequest.BodyPublishers.ofFile(archivo.toPath()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200 || response.statusCode() == 201) {
            // Retornar la URL pública de la imagen
            return SUPABASE_URL + "/storage/v1/object/public/" + BUCKET_NAME + "/" + nombreArchivo;
        } else {
            throw new RuntimeException("Error al subir imagen (HTTP " + response.statusCode() + "): " + response.body());
        }
    }
}

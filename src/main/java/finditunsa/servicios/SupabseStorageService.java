package finditunsa.servicios;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.UUID;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Almacenamiento de imágenes en Supabase Storage
 */
public class SupabaseStorageService {

    // Datos del proyecto de Supabase (la clave publishable es la pública, pensada para clientes)
    private static final String SUPABASE_URL = "https://ajequbkedaqbeblwrtrr.supabase.co";
    private static final String SUPABASE_ANON_KEY = "sb_publishable_ReYa9spgypnXID4murtCnQ_x2j7M5ou";
    // Nombre del bucket que crea el Integrante 1 en Supabase
    private static final String BUCKET_NAME = "imagenes-reportes";

    // Sube la imagen al bucket y devuelve su URL pública (o null si no hay archivo)
    public String subirImagen(File archivo) throws Exception {
        if (archivo == null) return null;

        // Se genera un nombre único con UUID para no sobreescribir imágenes de otros reportes
        String nombreOriginal = archivo.getName();
        int punto = nombreOriginal.lastIndexOf(".");
        // Si el archivo no tiene extensión se deja vacía en lugar de fallar
        String extension = punto >= 0 ? nombreOriginal.substring(punto) : "";
        String nombreArchivo = UUID.randomUUID().toString() + extension;

        // Dirección de la API de Storage donde se sube el archivo
        String endpoint = SUPABASE_URL + "/storage/v1/object/" + BUCKET_NAME + "/" + nombreArchivo;

        // Se detecta el tipo de archivo (image/png, image/jpeg...); si no se puede, se asume JPEG
        String mimeType = Files.probeContentType(archivo.toPath());
        if (mimeType == null) mimeType = "image/jpeg";

        // Petición HTTP POST con el archivo como cuerpo y la clave en el encabezado
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Authorization", "Bearer " + SUPABASE_ANON_KEY)
                .header("Content-Type", mimeType)
                .POST(HttpRequest.BodyPublishers.ofFile(archivo.toPath()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200 || response.statusCode() == 201) {
            // Subida correcta: se devuelve la URL pública para guardarla en la BD (columna foto_url)
            return SUPABASE_URL + "/storage/v1/object/public/" + BUCKET_NAME + "/" + nombreArchivo;
        } else {
            // Si falla, se informa el código HTTP y el mensaje de Supabase
            throw new RuntimeException("Error al subir imagen (HTTP " + response.statusCode() + "): " + response.body());
        }
    }
}

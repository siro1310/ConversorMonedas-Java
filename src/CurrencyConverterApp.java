import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class CurrencyConverterApp {

    // 🔑 Clave API personal
    private static final String API_KEY = "4e47d9b546946b7cd7730df1";
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== CONVERSOR DE MONEDAS (API Real) ===");

        System.out.print("Ingrese la moneda origen (por ejemplo, USD, EUR, COP): ");
        String fromCurrency = scanner.nextLine().trim().toUpperCase();

        System.out.print("Ingrese la moneda destino (por ejemplo, USD, EUR, COP): ");
        String toCurrency = scanner.nextLine().trim().toUpperCase();

        System.out.print("Ingrese el monto a convertir: ");
        double amount = scanner.nextDouble();

        try {
            double result = convertCurrency(fromCurrency, toCurrency, amount);
            System.out.printf("%.2f %s = %.2f %s%n", amount, fromCurrency, result, toCurrency);
        } catch (Exception e) {
            System.out.println("❌ Error al realizar la conversión: " + e.getMessage());
        }

        scanner.close();
    }

    public static double convertCurrency(String from, String to, double amount) throws IOException, InterruptedException {
        // Construir la URL para la solicitud HTTP
        String url = BASE_URL + API_KEY + "/pair/" + from + "/" + to;

        // Cliente HTTP
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // Enviar solicitud
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Verificar código de estado
        if (response.statusCode() != 200) {
            throw new IOException("Respuesta HTTP inválida: " + response.statusCode());
        }

        // Analizar JSON
        JSONObject json = new JSONObject(response.body());

        if (!json.has("conversion_rate")) {
            throw new IOException("No se encontró la tasa de conversión en la respuesta.");
        }

        double rate = json.getDouble("conversion_rate");
        return amount * rate;
    }
}


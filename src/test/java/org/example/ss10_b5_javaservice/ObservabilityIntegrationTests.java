package org.example.ss10_b5_javaservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class ObservabilityIntegrationTests {
    private static final Pattern REQUEST_ID_PATTERN = Pattern.compile("\"requestId\":\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Test
    void checkoutLogsEveryStepWithSameRequestIdAndOnlyOneCentralizedError(CapturedOutput output) throws Exception {
        String requestBody = """
                {"orderCode":"RKS-OBS-TEST","amount":250000}
                """;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/orders/checkout"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(500, response.statusCode());
        assertTrue(response.body().contains("Inventory Update Failed"));

        String requestId = extractRequestId(response.body());
        String logs = output.getOut() + output.getErr();

        assertTrue(logs.contains("\"requestId\":\"" + requestId + "\""));
        assertTrue(logs.contains("OrderService received checkout request for orderCode RKS-OBS-TEST"));
        assertTrue(logs.contains("PaymentService processed payment for orderCode RKS-OBS-TEST"));
        assertTrue(logs.contains("InventoryService started stock deduction for orderCode RKS-OBS-TEST"));
        assertTrue(logs.contains("[" + requestId + "] - [InventoryService.reduceStock] - Error: Inventory Update Failed"));
        assertEquals(1, countOccurrences(logs, "\"level\":\"ERROR\",\"requestId\":\"" + requestId + "\""));
        assertFalse(logs.contains("[OrderService.checkout] - Error: Inventory Update Failed"));
    }

    private String extractRequestId(String responseBody) {
        Matcher matcher = REQUEST_ID_PATTERN.matcher(responseBody);
        assertTrue(matcher.find(), "Response body must contain requestId");
        return matcher.group(1);
    }

    private int countOccurrences(String source, String target) {
        int count = 0;
        int index = 0;
        while ((index = source.indexOf(target, index)) >= 0) {
            count++;
            index += target.length();
        }
        return count;
    }
}

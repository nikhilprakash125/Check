package com.example.healthrx.submission;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class HealthRxService implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public HealthRxService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) {
        generateAndSubmit();
    }

    private void generateAndSubmit() {
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");
        requestBody.put("email", "john@example.com");

        try {
            System.out.println("Sending request to generate webhook...");
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(generateUrl, requestBody, WebhookResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                WebhookResponse webhookResponse = response.getBody();
                String webhookUrl = webhookResponse.getWebhookUrl();
                String accessToken = webhookResponse.getAccessToken();

                System.out.println("Successfully generated webhook.");
                System.out.println("Webhook URL: " + webhookUrl);

                if (webhookUrl == null || accessToken == null) {
                    System.err.println("Error: Webhook URL or Access Token is null. Check DTO and API response.");
                    ResponseEntity<String> rawResponse = restTemplate.postForEntity(generateUrl, requestBody, String.class);
                    System.err.println("Raw Response: " + rawResponse.getBody());
                    return;
                }

                submitSolution(webhookUrl, accessToken);

            } else {
                System.err.println("Failed to generate webhook. Status code: " + response.getStatusCodeValue());
                System.err.println("Response Body: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("An error occurred during webhook generation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void submitSolution(String webhookUrl, String accessToken) {
        String sqlQuery = """
            SELECT
                e1.EMP_ID,
                e1.FIRST_NAME,
                e1.LAST_NAME,
                d.DEPARTMENT_NAME,
                COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
            FROM
                EMPLOYEE e1
            JOIN
                DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
            LEFT JOIN
                EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB
            GROUP BY
                e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
            ORDER BY
                e1.EMP_ID DESC;
            """;

        SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);

        try {
            System.out.println("\nSubmitting the SQL query solution...");

            ResponseEntity<String> submissionResponse = restTemplate.postForEntity(webhookUrl, entity, String.class);

            if (submissionResponse.getStatusCode().is2xxSuccessful()) {
                System.out.println("Solution submitted successfully!");
                System.out.println("Response: " + submissionResponse.getBody());
            } else {
                System.err.println("Failed to submit solution. Status code: " + submissionResponse.getStatusCodeValue());
                System.err.println("Response Body: " + submissionResponse.getBody());
            }

        } catch (Exception e) {
            System.err.println("An error occurred during solution submission: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
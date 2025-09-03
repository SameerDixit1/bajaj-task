package com.example.demo;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class WorkflowService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void startProcess() {
        try {
            // Step 1: Register yourself
            String registerUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> requestBody = Map.of(
                    "name", "Sam Dixit",
                    "regNo", "REG123547",   // <-- replace with your reg no
                    "email", "sam@gmail.com"
            );

            ResponseEntity<Map<String, Object>> response =
                    restTemplate.postForEntity(registerUrl, requestBody, (Class<Map<String, Object>>)(Class<?>)Map.class);

            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null) {
                throw new RuntimeException("Empty response from API");
            }

            String webhookUrl = (String) responseBody.get("webhook");
            String accessToken = (String) responseBody.get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            // Step 2: Write your SQL query
            String finalQuery = "SELECT * FROM students;"; // <-- replace with your actual SQL answer

            // Step 3: Submit SQL
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            Map<String, String> answerBody = Map.of("finalQuery", finalQuery);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(answerBody, headers);

            ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Submission response: " + submitResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

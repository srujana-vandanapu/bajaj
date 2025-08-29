package com.round1.bajaj;


import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BajajApplication.class, args);
    }

    @Override
    public void run(String... args) {
        try {
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

            Map<String, String> body = new HashMap<>();
            body.put("name", "Srujana");    
            body.put("regNo", "22BCE9662");   
            body.put("email", "vandanapusrujana2005@gmail.com"); 

            ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String webhookUrl = (String) response.getBody().get("webhookUrl");
                String accessToken = (String) response.getBody().get("accessToken");

                System.out.println("Webhook URL: " + webhookUrl);
                System.out.println("Access Token: " + accessToken);

                String sqlQuery =
                        "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
                        "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                        "FROM EMPLOYEE e1 " +
                        "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                        "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB " +
                        "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                        "ORDER BY e1.EMP_ID DESC;";

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(accessToken);

                Map<String, String> payload = new HashMap<>();
                payload.put("finalQuery", sqlQuery);

                HttpEntity<Map<String, String>> request = new HttpEntity<>(payload, headers);

                ResponseEntity<String> submitResponse =
                        restTemplate.postForEntity(webhookUrl, request, String.class);

                System.out.println("Submission Response: " + submitResponse.getBody());
            } else {
                System.out.println("Failed to generate webhook!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


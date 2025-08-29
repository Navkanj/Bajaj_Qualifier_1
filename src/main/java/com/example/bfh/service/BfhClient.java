package com.example.bfh.service;

import com.example.bfh.dto.GenerateWebhookRequest;
import com.example.bfh.dto.GenerateWebhookResponse;
import com.example.bfh.dto.SubmitRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class BfhClient {

    private final WebClient webClient;
    private final String name;
    private final String regNo;
    private final String email;
    private final String generatePath;
    private final String defaultSubmitPath;

    public BfhClient(WebClient.Builder builder,
                     @Value("${bfh.baseUrl}") String baseUrl,
                     @Value("${bfh.name}") String name,
                     @Value("${bfh.regNo}") String regNo,
                     @Value("${bfh.email}") String email,
                     @Value("${bfh.generatePath}") String generatePath,
                     @Value("${bfh.defaultSubmitPath}") String defaultSubmitPath) {

        this.webClient = builder.baseUrl(baseUrl).build();
        this.name = name;
        this.regNo = regNo;
        this.email = email;
        this.generatePath = generatePath;
        this.defaultSubmitPath = defaultSubmitPath;
    }

    // Step 1: generate webhook + token
    public GenerateWebhookResponse generate() {
        var req = new GenerateWebhookRequest(name, regNo, email);
        return webClient.post()
                .uri(generatePath)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();
    }

    // Step 2: submit the SQL query
    public void submit(String webhookUrl, String accessToken, String finalQuery) {
        String path = (webhookUrl != null && !webhookUrl.isBlank())
                ? webhookUrl
                : defaultSubmitPath;

        webClient.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new SubmitRequest(finalQuery))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}

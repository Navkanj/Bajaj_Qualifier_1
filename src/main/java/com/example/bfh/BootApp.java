package com.example.bfh;

import com.example.bfh.service.BfhClient;
import com.example.bfh.service.SqlSolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BootApp {

    @Value("${bfh.regNo}")
    private String regNo;

    @Value("${bfh.finalQueryOverride:}")
    private String finalQueryOverride;

    public static void main(String[] args) {
        SpringApplication.run(BootApp.class, args);
    }

    @Bean
    ApplicationRunner run(BfhClient client, SqlSolver solver) {
        return args -> {
            var gen = client.generate();

            String query = (finalQueryOverride != null && !finalQueryOverride.isBlank())
                    ? finalQueryOverride
                    : solver.solve(regNo);

            client.submit(gen.webhook(), gen.accessToken(), query);

            System.out.println("✅ Submission done!");
        };
    }
}

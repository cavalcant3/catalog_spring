package com.example.catalog.integration;

import com.example.catalog.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProductIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    // Testa o fluxo completo de criar um produto via POST e recuperar via GET
    @Test
    void createAndGetFlow(){
        String base = "http://localhost:" + port + "/products";

        String body = "{\"name\":\"Câmera\",\"price\":800.00,\"stock\":2}";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(body, headers);

        ResponseEntity<Product> created = rest.postForEntity(base, request, Product.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        assertNotNull(created.getBody().getId());

        String location = created.getHeaders().getLocation().getPath();
        String url = "http://localhost:" + port + location;

        ResponseEntity<Product> got = rest.getForEntity(url, Product.class);
        assertEquals(HttpStatus.OK, got.getStatusCode());
        assertEquals("Câmera", got.getBody().getName());
    }


    // Testa se o endpoint de health responde com status 200
    @Test
    void healthUp(){
        String base = "http://localhost:" + port + "/products/health";
        ResponseEntity<Map> r = rest.getForEntity(base, Map.class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("UP", r.getBody().get("status"));
    }
}

package com.example.catalog.controller;

import com.example.catalog.domain.Product;
import com.example.catalog.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ProductService service;
    // Testa se GET /products retorna 200
    @Test
    void list_returnsJsonArray() throws Exception {
        Product p = new Product();
        p.setId(UUID.randomUUID());
        p.setName("Mouse");
        p.setPrice(new BigDecimal("50"));
        p.setStock(3);

        Mockito.when(service.findAll()).thenReturn(List.of(p));

        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", is("Mouse")));
    }

    // Testa se POST /products cria um produto retornando 201 Created e Location com o ID
    @Test
    void create_returns201() throws Exception {
        Product created = new Product();
        created.setId(UUID.randomUUID());
        created.setName("Teclado");
        created.setPrice(new BigDecimal("120"));
        created.setStock(5);

        Mockito.when(service.create(Mockito.any())).thenReturn(created);

        String body = "{\"name\":\"Teclado\",\"price\":120,\"stock\":5}";

        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/products/")));
    }
}

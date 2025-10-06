package com.example.catalog.service;

import com.example.catalog.domain.Product;
import com.example.catalog.exception.ResourceNotFoundException;
import com.example.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductServiceTest {

    private ProductRepository repository;
    private ProductService service;

    @BeforeEach
    void setup(){
        repository = Mockito.mock(ProductRepository.class);
        service = new ProductService(repository);
    }

    // Testa se um produto é salvo e recebe um ID
    @Test
    void create_validatesAndSaves(){
        Product p = new Product();
        p.setName("Notebook");
        p.setPrice(new BigDecimal("1999.90"));
        p.setStock(10);

        when(repository.save(any())).thenAnswer(inv -> {
            Product saved = inv.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        Product created = service.create(p);

        assertNotNull(created.getId());
        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        assertEquals("Notebook", captor.getValue().getName());
    }

    // Testa se buscar por ID inexistente lança exceção
    @Test
    void findById_notFoundThrows(){
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));
    }

    // Testa se o endpoint update copia os campos corretamente para o produto existente
    @Test
    void update_copiesFields(){
        UUID id = UUID.randomUUID();
        Product existing = new Product();
        existing.setId(id);
        existing.setName("Old");
        existing.setPrice(new BigDecimal("10"));
        existing.setStock(1);

        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product data = new Product();
        data.setName("New");
        data.setPrice(new BigDecimal("20"));
        data.setStock(5);

        Product updated = service.update(id, data);
        assertEquals("New", updated.getName());
        assertEquals(new BigDecimal("20"), updated.getPrice());
        assertEquals(5, updated.getStock());
    }

    // Testa se valores inválidos (preço negativo) são rejeitados
    @Test
    void validate_rejectsNegativeValues(){
        Product p = new Product();
        p.setName("X");
        p.setPrice(new BigDecimal("-1"));
        p.setStock(0);
        assertThrows(IllegalArgumentException.class, () -> service.create(p));
    }
}

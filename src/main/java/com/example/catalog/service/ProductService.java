package com.example.catalog.service;

import com.example.catalog.domain.Product;
import com.example.catalog.exception.ResourceNotFoundException;
import com.example.catalog.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll(){
        return repository.findAll();
    }


    public Product findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));

    }

    @Transactional
    public Product create(Product p){
        validate(p);
        p.setId(null);
        return repository.save(p);
    }

    @Transactional
    public Product update(UUID id, Product p){
        validate(p);
        Product existing = findById(id);
        existing.setName(p.getName());
        existing.setPrice(p.getPrice());
        existing.setStock(p.getStock());
        return repository.save(existing);
    }

    @Transactional
    public void delete(UUID id){
        Product existing = findById(id);
        repository.delete(existing);
    }

    private void validate(Product p){
        if (p.getName()==null || p.getName().isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        if (p.getPrice()==null || p.getPrice().signum()<0)
            throw new IllegalArgumentException("Preço não pode ser negativo");
        if (p.getStock()<0)
            throw new IllegalArgumentException("Estoque não pode ser negativo");
    }
}

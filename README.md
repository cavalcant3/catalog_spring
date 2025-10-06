# Product Catalog (Spring Boot)

Projeto pequeno para praticar **testes** (unitários, controller, integração) e **cobertura** com JaCoCo.

## Rodar
```bash
./mvnw spring-boot:run   # se usar wrapper
# ou
mvn spring-boot:run
```

## Endpoints
- `GET /products/health` → status
- `POST /products`
- `GET /products`
- `GET /products/{id}`
- `PUT /products/{id}`
- `DELETE /products/{id}`

## Testes
```bash
mvn test
# relatório de cobertura:
# target/site/jacoco/index.html
```

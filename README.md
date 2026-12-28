# Parking Cloud

API de estacionamento em Java 17 e Spring Boot (projeto DIO).

## Como rodar

Precisa de Java 17 e Docker.

```bash
cd parking-cloud-project
cp .env.example .env      # preencha as senhas
docker compose up -d
set -a; . ./.env; set +a
./mvnw spring-boot:run
```

Documentação da API: http://localhost:8080/swagger-ui.html

## Endpoints (todos com Basic Auth)

| Método | Caminho | Ação |
|---|---|---|
| GET | /parking | Lista |
| GET | /parking/{id} | Consulta |
| POST | /parking | Entrada |
| PUT | /parking/{id} | Edita |
| POST | /parking/{id} | Saída e cobrança |
| DELETE | /parking/{id} | Exclui |

## Cobrança

R$ 5 na primeira hora, R$ 2 por hora adicional iniciada, teto de R$ 20 a cada 24h.

## Testes

`./mvnw test` (precisa do Docker).

## Banco existente

As migrações rodam na inicialização. Faça backup antes de atualizar.

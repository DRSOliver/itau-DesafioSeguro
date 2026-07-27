# Seguro — Cálculo de Cotação de Seguro

Desafio Software Engineer: API que calcula o valor do seguro de um veículo com base no seu valor de mercado e na UF do cliente.

## Regras de negócio

| Valor do veículo | UF | % do cálculo |
|---|---|---|
| ≤ 70.000 | qualquer, exceto SP | 4% |
| ≤ 70.000 | SP | 5% |
| \> 70.000 e < 100.000 | qualquer | 5.5% |
| ≥ 100.000 | qualquer | 6% |

## Tecnologias

- Java 21
- Spring Boot 3.3.4 (Web, Validation, Actuator)
- Maven
- Lombok
- JUnit 5, Mockito, AssertJ
- JaCoCo (cobertura de testes)

## Arquitetura

O projeto segue arquitetura hexagonal (Ports & Adapters):

```
domain/            regras e modelos de negócio puros (Customer, Vehicle, RateNotFoundException)
application/
  port/in           porta de entrada (InsuranceCalculationPort)
  port/out          porta de saída (InsuranceRepositoryPort)
  service           regra de cálculo das taxas (CalculateInsuranceService)
infra/
  usecase           implementação da porta de entrada
  adapter           implementação da porta de saída
  config            tratamento centralizado de erros (GlobalExceptionHandler)
entrypoint/
  api               controller REST e DTOs de request/response
```

## Como rodar

```bash
mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

## Endpoints

### `POST /cotacoesSeguro`

Calcula a cotação de seguro para um cliente.

**Request**
```json
{
  "customer": {
    "name": "João",
    "document": "123.456.789-10",
    "birthday": "1990-07-10",
    "location": "MG",
    "vehicle_value": 70000
  }
}
```

**Response `201 Created`**
```json
{
  "customer": {
    "name": "João",
    "location": "MG",
    "value": 2800.00
  }
}
```

**Erros**

| Status | Quando ocorre |
|---|---|
| `400 Bad Request` | Campo obrigatório ausente no request |
| `422 Unprocessable Entity` | Não foi possível determinar uma faixa de cálculo para o valor informado |
| `500 Internal Server Error` | Erro inesperado |

Todas as respostas de erro seguem o formato:
```json
{
  "dataHora": "2026-07-26T14:32:00",
  "status": 400,
  "erro": "Requisição Inválida",
  "mensagem": "O campo 'vehicle_value' é obrigatório",
  "caminho": "/cotacoesSeguro"
}
```

### `GET /actuator/health`

Health check da aplicação.

## Testes

```bash
mvn test
```

A suíte cobre: regra de cálculo das taxas (todas as faixas e limites), mapeamento entre as camadas (use case, adapter, DTOs), tratamento de erros e um teste de integração ponta a ponta via `MockMvc`.

## Cobertura de testes

O relatório é gerado automaticamente pelo JaCoCo a cada `mvn test`, em:

```
target/site/jacoco/index.html
```
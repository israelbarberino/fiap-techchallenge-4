# Guia rapido de demonstracao

## Endpoint publicado

`https://rrovoztcb4.execute-api.us-east-1.amazonaws.com`

## Postman

1. Importe `postman/fiap-techchallenge-4.postman_collection_online.json`.
2. Importe `postman/fiap-techchallenge-4.postman_environment.json` e selecione o environment `fiap-techchallenge-4`.
3. Execute `Healthcheck`:
   - `GET {{baseUrl}}/healthcheck`
4. Execute `Criar avaliação crítica`:
   - `POST {{baseUrl}}/avaliacao`
   - Header `Content-Type: application/json`
   - Corpo:

```json
{
  "descricao": "Muito ruim",
  "nota": 2
}
```

Uma nota de `2` gera urgencia `CRITICA` e aciona o alerta por e-mail. A data apresentada no e-mail usa o horario de Brasilia (`BRT`).

## Regras de urgencia

- `0` a `5`: `CRITICA`
- `6` a `7`: `MEDIA`
- `8` a `9`: `BAIXA`
- `10`: `MINIMA`

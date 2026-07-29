# fiap-techchallenge-4

## Objetivo

Implementar uma API serverless para registro e tratamento de feedbacks, com arquitetura hexagonal simplificada, usando Java 21, Quarkus, AWS Lambda e AWS SAM.

## Arquitetura

Padrao Ports and Adapters (Clean Architecture simplificada):

- Domain: entidades, enums e value objects.
- Application: casos de uso e portas de entrada/saida.
- Adapters Inbound: handlers Lambda que recebem eventos e delegam para casos de uso.
- Adapters Outbound: integracoes com DynamoDB, EventBridge e SES via ports.
- Config: composicao dos casos de uso com adapters.

## Diagrama Mermaid

```mermaid
flowchart LR
  Client[Cliente HTTP] -->|POST /avaliacao| API[API Gateway HTTP API]
  API --> CF[Lambda CreateFeedback]
  CF --> UC1[CreateFeedbackUseCase]
  UC1 --> DDB[(DynamoDB Feedback)]
  UC1 --> EB[EventBridge default bus]

  EBR[Rule FeedbackCreatedRule] --> CN[Lambda CriticalNotification]
  EB --> EBR
  CN --> UC2[NotifyCriticalFeedbackUseCase]
  UC2 -->|nota de 0 a 5| SES1[SES SendEmail]

  SCH[Rule WeeklyReportScheduleRule cron MON 09:00 UTC] --> WR[Lambda WeeklyReport]
  WR --> UC3[GenerateWeeklyReportUseCase]
  UC3 --> DDB
  UC3 --> SES2[SES SendEmail]

  CF --> CW1[CloudWatch Logs]
  CN --> CW2[CloudWatch Logs]
  WR --> CW3[CloudWatch Logs]
```

## Estrutura

- src/main/java/br/com/fiap/techchallenge4/domain
- src/main/java/br/com/fiap/techchallenge4/application
- src/main/java/br/com/fiap/techchallenge4/adapters/inbound
- src/main/java/br/com/fiap/techchallenge4/adapters/outbound
- src/main/java/br/com/fiap/techchallenge4/config
- template.yaml
- .github/workflows/deploy.yml

## Tecnologias

- Java 21
- Quarkus
- Maven
- AWS Lambda
- AWS SAM
- API Gateway HTTP API
- DynamoDB
- EventBridge
- SES
- GitHub Actions

## Como executar

Pre-requisitos:

- Java 21
- Maven 3.9+
- AWS SAM CLI
- AWS CLI configurado

Comandos:

```bash
mvn clean verify
mvn package
ls target/function.zip
sam local start-api
```

API local:

- POST <http://127.0.0.1:3000/avaliacao>
- GET <http://127.0.0.1:3000/healthcheck>

Para gravacao de video com Postman:

1. Importe a collection [postman/fiap-techchallenge-4.postman_collection.json](postman/fiap-techchallenge-4.postman_collection.json) e o environment [postman/fiap-techchallenge-4.postman_environment.json](postman/fiap-techchallenge-4.postman_environment.json).
2. Selecione o environment `fiap-techchallenge-4`.
3. A collection local usa `baseUrl` igual a `http://127.0.0.1:3000`. Para uso local, mantenha esse valor.
4. Suba a API local com `sam local start-api --template template.yaml`.
5. Execute primeiro o request `Healthcheck` e depois o request `Criar avaliação crítica`.
6. A collection online e o environment importado apontam para `https://rrovoztcb4.execute-api.us-east-1.amazonaws.com`.
7. Se quiser alternar rapido entre local e AWS, edite apenas o valor da variavel `baseUrl` no environment importado.
8. O passo a passo da apresentacao e o resumo dos endpoints estao em [docs/video-guide.md](docs/video-guide.md).

Exemplo de payload:

```json
{
  "descricao": "Excelente atendimento",
  "nota": 8
}
```

## API publicada

Base URL: `https://rrovoztcb4.execute-api.us-east-1.amazonaws.com`

### Criar avaliacao

- Metodo: `POST /avaliacao`
- Header: `Content-Type: application/json`
- Corpo:

```json
{
  "descricao": "Muito ruim",
  "nota": 2
}
```

No Postman, importe `postman/fiap-techchallenge-4.postman_collection_online.json`, selecione o environment `fiap-techchallenge-4` e execute `Criar avaliação crítica`.

### Healthcheck

- Metodo: `GET /healthcheck`
- URL: `https://rrovoztcb4.execute-api.us-east-1.amazonaws.com/healthcheck`

> A urgencia nao e enviada no corpo. Ela e calculada no servidor a partir da nota.

## Como fazer deploy

Manual:

```bash
mvn clean package
sam deploy \
  --template-file template.yaml \
  --stack-name fiap-techchallenge-4 \
  --region us-east-1 \
  --capabilities CAPABILITY_IAM \
  --resolve-s3 \
  --parameter-overrides SesFromEmail=iluizfranca@gmail.com SesToEmail=iluizfranca@gmail.com \
  --no-confirm-changeset \
  --no-fail-on-empty-changeset
```

GitHub Actions:

- Workflow: .github/workflows/deploy.yml
- Secrets esperados:
- AWS_ACCESS_KEY_ID
- AWS_SECRET_ACCESS_KEY
- AWS_REGION
- SES_FROM_EMAIL
- SES_TO_EMAIL

Pre-requisito para envio de e-mail:

- A pilha solicita a verificacao da identidade `iluizfranca@gmail.com` no SES. Confirme o link enviado por e-mail na mesma regiao do deploy antes do primeiro envio.
- Em uma conta SES sandbox, remetente e destinatario precisam estar verificados. Como ambos usam o mesmo endereco, uma identidade confirmada atende aos dois papeis.

## Como testar

Testes automatizados:

```bash
mvn test
```

Teste da API local:

```bash
sam local start-api --template template.yaml
```

Enviar uma requisicao POST para /avaliacao com `descricao` e `nota`.

## Monitoramento

- CloudWatch Logs por Lambda:
- /aws/lambda/CreateFeedback
- /aws/lambda/CriticalNotification
- /aws/lambda/WeeklyReport
- CloudWatch Metrics de Lambda, API Gateway e EventBridge.

## Lambdas

- CreateFeedback: recebe feedback via HTTP, cria registro e publica evento FeedbackCreated.
- CriticalNotification: processa evento FeedbackCreated e notifica por e-mail apenas notas de 0 a 5.
- WeeklyReport: executa semanalmente, lista as avaliacoes e envia os totais diarios e por urgencia.

## Banco

- DynamoDB
- Tabela: Feedback
- Chave primaria: feedbackId (String)
- Billing mode: PAY_PER_REQUEST

## API

- Tipo: API Gateway HTTP API
- Endpoint principal: POST /avaliacao
- Healthcheck: GET /healthcheck
- Contrato de entrada:
- descricao: string de 3 a 2000 caracteres
- nota: inteiro de 0 a 10
- Urgencia calculada no servidor: 0-5 CRITICA, 6-7 MEDIA, 8-9 BAIXA e 10 MINIMA.

## Fluxo

1. Cliente envia POST /avaliacao com descricao e nota.
2. CreateFeedbackHandler delega para CreateFeedbackUseCase.
3. Caso de uso persiste no DynamoDB e publica FeedbackCreated no EventBridge.
4. Rule FeedbackCreated aciona CriticalNotification Lambda.
5. Use case notifica via SES apenas para notas de 0 a 5 (CRITICA).
6. Schedule semanal aciona WeeklyReport Lambda.
7. Use case lista as avaliacoes e envia totais diarios e por urgencia via SES.

## Limitacoes

- Sem autenticacao/autorizacao na API.
- Sem paginacao e sem consultas avancadas de feedback.
- findBetween usa Scan no DynamoDB (adequado para escopo academico, nao otimizado para alto volume).
- Sem DLQ, retry policy customizada e alarmes detalhados.
- Sem testes de integracao com servicos AWS reais.

## Validacao pos-deploy

```bash
# 1. Stack criada
aws cloudformation describe-stacks --stack-name fiap-techchallenge-4

# 2. Outputs
aws cloudformation describe-stacks --stack-name fiap-techchallenge-4 \
  --query "Stacks[0].Outputs"

# 3. Lambdas
aws lambda list-functions --query "Functions[?contains(FunctionName,'fiap-techchallenge-4')].FunctionName"

# 4. DynamoDB
aws dynamodb describe-table --table-name Feedback

# 5. EventBridge
aws events list-rules --name-prefix Feedback
aws events list-rules --name-prefix WeeklyReport

# 6. Log groups
aws logs describe-log-groups --log-group-name-prefix /aws/lambda/

# 7. Smoke test API
curl -X POST https://rrovoztcb4.execute-api.us-east-1.amazonaws.com/avaliacao \
  -H "Content-Type: application/json" \
  -d '{"descricao":"Teste deploy","nota":5}'
```

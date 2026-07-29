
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

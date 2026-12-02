# Mensageria – registro de ocorrências

```
Mobile / Web ─POST /api/ocorrencias─> Gateway ─> occurrence-service ─> MariaDB
                                                      │ (após salvar)
                                                      ▼
                              RabbitMQ: exchange "bluedev.ocorrencias"
                                        routing key "ocorrencia.registrada"
                                                      ▼
                              fila "notificacoes.ocorrencia-registrada"
                                                      ▼
Mobile (ADM) <─SSE /api/notificacoes/stream─ Gateway <─ notification-service
```

- **Produtor:** `occurrence-service`, publica depois do commit. Se o RabbitMQ estiver fora, a ocorrência é salva mesmo assim e o erro fica no log (o evento não é reenviado).
- **Consumidor:** `notification-service` (porta 8084). Mensagens com erro vão para a fila `.dlq`.
- **Mobile:** com o usuário ADM logado, recebe o evento e mostra uma notificação do Android. Não avisa quem criou a ocorrência.

## Como testar

1. Na raiz: `docker compose up -d --build`
2. No celular/emulador: `cd "Bluedev - Mobile"`, `flutter pub get`, `flutter run`. O padrão `http://10.0.2.2:8080` serve para o emulador; em celular físico use `flutter run --dart-define=API_BASE_URL=http://IP_DO_COMPUTADOR:8080`.
3. Entre como ADM e permita as notificações.
4. Registre uma ocorrência pelo site (ou pela API) com outro usuário.
5. Painel do RabbitMQ: http://localhost:15672 (`bluedev` / `bluedev_pass`).

Para ver a fila segurando mensagens: `docker compose stop notification-service`, registre uma ocorrência, confira a fila no painel e rode `docker compose start notification-service`.

## Limitações

- A notificação chega só com o app aberto ou recém-minimizado. Com o app fechado seria preciso push (ex.: Firebase Cloud Messaging).
- Quem estava desconectado não recebe o aviso do Android depois; o sino da tela Início continua mostrando o que não foi lido.
- O endpoint de notificações não exige autenticação, como o restante da API hoje.

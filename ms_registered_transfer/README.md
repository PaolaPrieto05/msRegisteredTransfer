# ms_registered_transfer

Microservicio de transferencias a cuentas inscritas (Banco Cordillera).

## Pruebas

```
.\gradlew.bat test
```

## Variables de entorno

| Variable | Descripción |
|---|---|
| `DB_URL` | `r2dbc:postgresql://host:5432/transferencias` |
| `DB_JDBC_URL` | `jdbc:postgresql://host:5432/transferencias` (Flyway) |
| `DB_USER` / `DB_PASSWORD` | Credenciales de PostgreSQL |
| `JWT_SECRET` | Clave HS256 (mínimo 32 bytes) |

## Endpoints (Parte 1)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/v1/transferencias` | Registra transferencia PENDIENTE (requiere `Idempotency-Key`) |
| GET | `/v1/transferencias/{id}` | Consulta una transferencia del titular |
| GET | `/v1/cuentas/{numero}/transferencias?pagina=0&tamanio=20` | Lista paginada |

El JWT debe incluir el claim `documento`.
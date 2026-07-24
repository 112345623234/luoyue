# QA Scripts

> 最后更新：2026-05-07 | 适用版本：v1.3.2

- `preflight-init.ps1`: dependency checks + database initialization + seed data import.
- `acceptance.ps1`: end-to-end happy-path acceptance (register/login -> create -> grab -> complete -> verify).
- `auth-enhance-test.ps1`: token refresh and logout tests.
- `concurrency-grab.ps1`: two-runner concurrent grab check for lock correctness.
- `api-full-test.ps1`: covers all implemented APIs with executable test calls.
- `repo-maintenance-check.ps1`: repository hygiene check for unrelated/conflicting changes.

## Run

```powershell
.\src\main\resources\qa\preflight-init.ps1
mvn -q spring-boot:run
.\src\main\resources\qa\api-full-test.ps1 -BaseUrl http://localhost:9046/api/v1
.\src\main\resources\qa\acceptance.ps1 -BaseUrl http://localhost:9046/api/v1
.\src\main\resources\qa\concurrency-grab.ps1 -BaseUrl http://localhost:9046/api/v1
.\src\main\resources\qa\repo-maintenance-check.ps1
```

## Notes

- Requires local service + mysql/redis/rabbitmq running.
- `preflight-init.ps1` imports SQL scripts in order and verifies `superadmin` and seed users.
- `concurrency-grab.ps1` defaults to taskId=1; adjust before running.
- `repo-maintenance-check.ps1` supports optional `-RunCompile` for compile verification.

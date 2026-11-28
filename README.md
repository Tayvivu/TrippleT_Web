# TripleT – Clothing Shop for Students

Web E-commerce Project (Java Spring Boot + PostgreSQL).
Gen Z style, affordable clothes for students. Guest + member pricing, coupon, simulated payment.
Repository: https://github.com/Tayvivu/TrippleT_Web

## Structure
| Folder | Content |
|---|---|
| `CODE/` | Spring Boot source (`pom.xml`, `docker-compose.yml`, `src/`) |
| `DATABASE/` | `schema.sql`, `sample-database-data.sql`, `README.md` |
| `DATA/` | `sample-data/`, `csv/` (sample images and optional CSV data) |
| `DOCUMENTATION/` | `STUDENT_INFO.md`, `SETUP.md`, `TEST_CASES.xlsx`, `FINAL_REPORT.pdf` |
| `VIDEO/` | `DEMO_LINK.txt` (YouTube demo link) |

## Quick Start (Dev)
```bash
cd CODE
cp .env.example .env
docker compose up -d db          # PostgreSQL 16
cp src/main/resources/application-example.properties src/main/resources/application.properties
mvn spring-boot:run
```
App: http://localhost:8080 — Full guide & seed accounts in [DOCUMENTATION/SETUP.md](DOCUMENTATION/SETUP.md).

## Git Workflow
`main` (stable) ← `develop` ← `feature/<name>`. Open a PR into `develop`, leader reviews and merges.
Commit small and often. Never commit `.env`, `application.properties`, `target/`, `.idea/`, `uploads/`.

## Team
| Member | Role |
|---|---|
| Nguyễn Hữu Tài | Leader / Backend |
| Nguyễn Văn Tấn Tài | Frontend (customer) |
| Nguyễn Quốc Thắng | Frontend (admin & accounts) |

# Expected findings

Use this as the answer key after a Grafyn scan of `main`. Line numbers are for the current `main`.

## Should be reported (26 on `main`)

| # | File | Line | Secret type | Scenarios |
|---|------|------|-------------|-----------|
| 1 | `deploy/gcp/reporting-sa.json` | 5 | GCP service-account private key | S6 |
| 2 | `deploy/keys/deploy_id_rsa` | 1 | RSA private key | S6 |
| 3 | `dotnet-inventory/appsettings.json` | 8 | SQL Server password (conn. string) | S6 |
| 4 | `dotnet-inventory/appsettings.json` | 9 | Azure Storage account key | S6 |
| 5 | `infra/.env` | 2 | Postgres password | S3 |
| 6 | `infra/.env` | 3 | AWS access key ID | S3,S4 |
| 7 | `infra/.env` | 4 | AWS secret access key | S3,S4 |
| 8 | `infra/docker-compose.yml` | 6 | Postgres password | S3 |
| 9 | `infra/docker-compose.yml` | 14 | MySQL password | S3 |
| 10 | `infra/k8s/billing-db-secret.yaml` | 9 | K8s Secret password (base64) | S6 |
| 11 | `infra/terraform/main.tf` | 3 | AWS access key ID | S3,S4 |
| 12 | `infra/terraform/main.tf` | 4 | AWS secret access key | S3,S4 |
| 13 | `infra/terraform/main.tf` | 14 | Postgres password | S3 |
| 14 | `java-orders/src/main/java/com/example/orders/LegacyArchiveDao.java` | 10 | MySQL password (inline in code) | S6 |
| 15 | `java-orders/src/main/resources/application.yml` | 8 | Spring datasource password | S6 |
| 16 | `java-orders/src/main/resources/db.properties` | 4 | Oracle JDBC password | S6 |
| 17 | `node-reporting/src/config.js` | 6 | MySQL password | S1,S2,S3 |
| 18 | `node-reporting/src/config.js` | 11 | AWS access key ID | S1,S2,S4 |
| 19 | `node-reporting/src/config.js` | 12 | AWS secret access key | S1,S2,S4 |
| 20 | `node-reporting/src/services/summarizer.js` | 3 | OpenAI API key (inline in code) | S6, S8 |
| 21 | `python-billing/app/config.py` | 9 | Postgres password | S1,S2,S3 |
| 22 | `python-billing/app/config.py` | 12 | AWS access key ID | S1,S2,S4 |
| 23 | `python-billing/app/config.py` | 13 | AWS secret access key | S1,S2,S4 |
| 24 | `python-billing/app/config.py` | 20 | SMTP password | S1,S2 |
| 25 | `python-billing/app/config.py` | 23 | JWT signing secret | S1,S2 |
| 26 | `scripts/backup_billing_db.sh` | 4 | Postgres password | S3 |

S8: the OpenAI key is shaped like a real `sk-proj-` key but is shorter and has no provider marker, the same way the keys in the Grafyn demo repo were made. A scanner that validates the real format will skip it.


## Azure set: should be reported (13 more on `main`)

Added Dec 8, 2026 for Azure remediation testing. IDs match [AZURE_REMEDIATION_TESTS.md](AZURE_REMEDIATION_TESTS.md). The 26 findings above are unchanged, so the total on `main` is now **39**.

| ID | File | Line | Secret type |
|----|------|------|-------------|
| A1 | `azure-claims-api/appsettings.json` | 8 | Azure SQL password (conn. string) |
| A2 | `azure-claims-api/appsettings.json` | 9 | Azure Service Bus SharedAccessKey |
| A3 | `azure-claims-api/appsettings.json` | 15 | Entra app client secret |
| A4 | `azure-claims-springboot/src/main/resources/application.yml` | 8 | Azure SQL password (Spring datasource) |
| A5 | `azure-claims-springboot/src/main/resources/application.yml` | 12 | Azure Service Bus SharedAccessKey |
| A6 | `azure-claims-springboot/src/main/resources/application.yml` | 22 | Entra app client secret (Spring OAuth2) |
| A7 | `azure-policy-tomcat/src/main/webapp/META-INF/context.xml` | 9 | Azure SQL password (Tomcat JNDI DataSource) |
| A8 | `azure-policy-tomcat/src/main/java/com/acme/policy/AttachmentStore.java` | 11 | Azure Storage account key (inline in code) |
| A9 | `azure-portal-netfx/Web.config` | 5 | Azure SQL password (conn. string) |
| A10 | `azure-portal-netfx/Web.config` | 9 | Azure Storage account key |
| A11 | `azure-portal-netfx/Web.config` | 12 | Entra app client secret |
| A12 | `azure-portal-netfx/Web.config` | 15 | SMTP password |
| A13 | `.github/workflows/deploy-claims-api.yml` | 17 | Entra client secret in azure/login creds |

## Should be reported from git history only (1)

| File | Line | Secret type | Notes |
|------|------|-------------|-------|
| `legacy/old_db.ini` | 5 | SQL Server `sa` password | Added in commit `4a536f2`, deleted in `499c5f2`. Not on `main`. |

## Should NOT be reported

| File | Why |
|------|-----|
| `python-billing/app/settings_safe.py` | Environment lookups, `${VAR}` reference and a `<placeholder>` |
| `negatives/safe_config.js` | `process.env` lookups and the literal `changeme` |
| `negatives/application-template.yml` | `${DB_PASSWORD}` reference |
| `infra/.env.example` | Empty values and a `<password>` placeholder |
| `deploy/gcp/reporting-sa.json` `private_key_id`, `client_id` | Identifiers, not secrets (only the `private_key` is) |

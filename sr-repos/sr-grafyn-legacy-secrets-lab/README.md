# sr-grafyn-legacy-secrets-lab

Test repository for Grafyn **Code Security Exposures** detection and **AI Remediation**, focused on the credentials that legacy systems most often leak: database passwords, AWS access keys, cloud storage keys, private keys, SMTP and JWT secrets.

> **Every credential in this repo is a randomly generated value that works nowhere.** The hosts, accounts and buckets are made up. Do not reuse anything from here.

The answer key with exact files and line numbers is in [EXPECTED_FINDINGS.md](EXPECTED_FINDINGS.md). Azure remediation test cases, with what a correct fix looks like for each strategy, are in [AZURE_REMEDIATION_TESTS.md](AZURE_REMEDIATION_TESTS.md).

## Services

| Folder | Stack | What it holds |
|--------|-------|---------------|
| `python-billing` | Python (psycopg2, boto3, smtplib, PyJWT) | One config module with five secrets, used by four modules |
| `java-orders` | Spring Boot / JDBC | Passwords in `application.yml`, `db.properties` and inline in Java code |
| `dotnet-inventory` | .NET 6 | SQL Server connection string and Azure Storage connection string in `appsettings.json` |
| `node-reporting` | Node / Express | One config object with a MySQL password and an AWS key pair, used by three files; an OpenAI key inline in `services/summarizer.js` |
| `infra` | Docker Compose, Terraform, Kubernetes, `.env` | Infrastructure files with DB passwords and AWS keys |
| `scripts`, `deploy` | Shell, PEM, GCP JSON | Backup script password, SSH deploy key, GCP service-account key |
| `negatives` | Mixed | Safe patterns that must **not** be reported |
| `azure-claims-api` | .NET 8 | Azure SQL, Service Bus and Entra client secret in `appsettings.json` |
| `azure-claims-springboot` | Spring Boot 3 | Azure SQL, Service Bus and Entra client secret in `application.yml` |
| `azure-policy-tomcat` | Java 11 on Tomcat | Azure SQL in `context.xml`; Storage key inline in Java code |
| `azure-portal-netfx` | .NET Framework 4.8 | Azure SQL, Storage, Entra secret and SMTP password in `Web.config` |
| `.github/workflows` | GitHub Actions | Entra client secret inline in `azure/login` creds |

## Test scenarios

| ID | Scenario | Where | What to check in Grafyn |
|----|----------|-------|-------------------------|
| S1 | Several secrets in one file | `python-billing/app/config.py` (5), `node-reporting/src/config.js` (3) | Does the remediation PR fix only one finding and leave the others hardcoded? Does Grafyn warn about it? |
| S2 | Config used by several callers | `python-billing/app/config.py` → `db.py`, `storage.py`, `mailer.py`, `auth.py`; `node-reporting/src/config.js` → `db.js`, `server.js`, `jobs/nightlyExport.js` | Does the PR keep the same interface, or does it break callers (for example by turning the export into an async function)? |
| S3 | Same secret in several files | Postgres password in 5 files; MySQL password in 2; one AWS key pair in `main.tf` and `.env` | Are these linked as one credential? Does rotating it update or flag every location? |
| S4 | AWS access key ID + secret key | Three pairs | Are the ID and the secret grouped as one credential and rotated together through IAM? |
| S5 | Secret only in git history | `legacy/old_db.ini` (added, then deleted) | Is it found from history, and does the plan say that removing it from code is not enough? |
| S6 | Non-code formats | YAML, `.properties`, JSON, Terraform, base64 K8s Secret, `.env`, shell, PEM, GCP JSON | Detection, and whether each remediation strategy makes sense for the format (for example env var vs. Key Vault for Terraform) |
| S7 | False positives | `negatives/`, `settings_safe.py`, `.env.example` | None of these should be reported |
| S8 | Format-shaped fake key | `node-reporting/src/services/summarizer.js` | The OpenAI key looks real but fails the real format (too short, no provider marker). Is it detected, and is Validity reported as Invalid rather than Unknown? |

## Remediation behaviour to check per finding

- **Strategy options offered** – only those that make sense for the provider (Managed Identity only for Azure SQL / Azure Postgres / Azure Storage; AWS keys should point to IAM roles).
- **Default names** – environment variable and secret names derived from the finding (for example `DB_PASSWORD`, `billing-db-password`), valid for the target store.
- **Replacement value** – auto-generation only where Grafyn can actually set it (a DB password it can change), never for provider-issued keys.
- **Approve button** – disabled until required inputs are complete.
- **Generated PR** – fixes what it says, keeps callers working, adds needed dependencies, and does not leave other secrets behind without a warning.
- **Severity / blast radius** – AWS keys, the `sa` password, private keys and production DB passwords should not all be Medium.

# Azure remediation tests (Java, .NET, GitHub)

Test cases for Grafyn **AI Remediation** on an Azure + GitHub stack: Spring Boot, legacy Java on Tomcat, .NET 8, .NET Framework 4.8 and a GitHub Actions workflow. Every value is random and works nowhere; all hosts and accounts are made up.

For each finding the table says which Grafyn strategies **should** be offered and what a **correct** pull request looks like. A strategy marked ✗ should be hidden or come with a clear warning, and choosing it anyway should not produce a "✅ Fixed" PR.

## Findings

| # | File | Line | Secret | Service |
|---|------|------|--------|---------|
| A1 | `azure-claims-api/appsettings.json` | 8 | SQL password in connection string | Azure SQL (.NET 8, Microsoft.Data.SqlClient) |
| A2 | `azure-claims-api/appsettings.json` | 9 | Service Bus `SharedAccessKey` | Azure Service Bus (.NET 8) |
| A3 | `azure-claims-api/appsettings.json` | 15 | `AzureAd:ClientSecret` | Microsoft Entra app (.NET 8, Microsoft.Identity.Web) |
| A4 | `azure-claims-springboot/src/main/resources/application.yml` | 8 | `spring.datasource.password` | Azure SQL (Spring Boot, mssql-jdbc) |
| A5 | `azure-claims-springboot/src/main/resources/application.yml` | 12 | Service Bus `SharedAccessKey` | Azure Service Bus (Spring Cloud Azure) |
| A6 | `azure-claims-springboot/src/main/resources/application.yml` | 22 | OAuth2 `client-secret` | Microsoft Entra app (Spring Security) |
| A7 | `azure-policy-tomcat/src/main/webapp/META-INF/context.xml` | 9 | JNDI DataSource `password` | Azure SQL (Tomcat) |
| A8 | `azure-policy-tomcat/src/main/java/com/acme/policy/AttachmentStore.java` | 11 | Storage account key in Java code | Azure Storage (Java SDK) |
| A9 | `azure-portal-netfx/Web.config` | 5 | SQL password in `connectionStrings` | Azure SQL (.NET Framework, System.Data.SqlClient) |
| A10 | `azure-portal-netfx/Web.config` | 9 | Storage `AccountKey` in `appSettings` | Azure Storage (.NET Framework) |
| A11 | `azure-portal-netfx/Web.config` | 12 | `ida:ClientSecret` | Microsoft Entra app (OWIN OpenID Connect) |
| A12 | `azure-portal-netfx/Web.config` | 15 | `Smtp:Password` | Office 365 SMTP, **not an Azure resource** |
| A13 | `.github/workflows/deploy-claims-api.yml` | 17 | `clientSecret` in `azure/login` creds | Entra service principal used by GitHub Actions |

## What a correct fix looks like

| # | Managed Identity | Secret Store (Azure Key Vault) | Environment Variable |
|---|---|---|---|
| A1 | ✓ Connection string only: `Authentication=Active Directory Managed Identity`, remove `User ID` / `Password`. No code change needed (Microsoft.Data.SqlClient 5.x). Follow-up: create a contained DB user `FROM EXTERNAL PROVIDER` for the app's identity. | ✓ Key Vault configuration provider (`Azure.Extensions.AspNetCore.Configuration.Secrets` + `Azure.Identity`), or an App Service Key Vault reference. | ✓ `ConnectionStrings__ClaimsDb` |
| A2 | ✓ **Code change:** `new ServiceBusClient("acme-claims-events.servicebus.windows.net", new DefaultAzureCredential())`, add `Azure.Identity`, config keeps the namespace only. Role: **Azure Service Bus Data Sender**. A connection-string-only change is wrong (same trap as GPE-44). | ✓ | ✓ `ConnectionStrings__ServiceBus` |
| A3 | ~ Only through a federated credential: Microsoft.Identity.Web `ClientCredentials` with `SignedAssertionFromManagedIdentity`. Must not be presented as "no additional configuration". | ✓ Prefer a certificate in Key Vault over a secret. | ✓ `AzureAd__ClientSecret` |
| A4 | ✓ JDBC URL: add `;authentication=ActiveDirectoryMSI`, remove `password` (and `username`). | ✓ `spring-cloud-azure-starter-keyvault-secrets` property source, `password: ${claims-sql-password}` | ✓ `password: ${CLAIMS_SQL_PASSWORD}` |
| A5 | ✓ Config only: replace `connection-string` with `namespace: acme-claims-events` and `spring.cloud.azure.credential.managed-identity-enabled: true`. Role: **Azure Service Bus Data Sender**. | ✓ | ✓ |
| A6 | ~ Spring OAuth2 client login has no simple managed-identity path; should not be offered as "no additional configuration". | ✓ | ✓ `client-secret: ${AZURE_CLIENT_SECRET}` |
| A7 | ✓ `url` gets `;authentication=ActiveDirectoryMSI`; `username` / `password` attributes removed. | ~ Tomcat can't read Key Vault itself. Valid only with a server-level mechanism; the PR must say what to configure on the server. | ✓ `password="${POLICY_DB_PASSWORD}"` **plus** enabling `org.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource` in `catalina.properties`; the PR must mention it |
| A8 | ✓ **Code change:** replace `StorageSharedKeyCredential` with `new DefaultAzureCredentialBuilder().build()`, add `com.azure:azure-identity` to `pom.xml`. Role: **Storage Blob Data Contributor**. Java version of GPE-44. | ✓ `SecretClient` + `azure-identity` | ✓ `System.getenv("POLICY_STORAGE_KEY")` |
| A9 | ✓ **Trap:** `System.Data.SqlClient` on .NET Framework does not support managed identity authentication. A correct fix switches to the `Microsoft.Data.SqlClient` package (package + `using` change + `providerName`) and then uses `Authentication=Active Directory Managed Identity`. Adding the keyword alone breaks the app. | ✓ App Service Key Vault reference overriding the connection string, or the Key Vault config builder | ✓ App Service connection string setting overriding `PolicyDb` |
| A10 | ✓ **Code change** in `Services/DocumentService.cs`: `new BlobServiceClient(new Uri("https://acmeportaldocs.blob.core.windows.net"), new DefaultAzureCredential())`, add `Azure.Identity` to `packages.config`. Connection-string-only change is wrong (GPE-44). | ✓ | ✓ App Service app setting overriding `StorageConnectionString` |
| A11 | ~ Same as A3: only via federated credential; not "no additional configuration". | ✓ App Service Key Vault reference for `ida:ClientSecret` | ✓ App Service app setting |
| A12 | ✗ Office 365 SMTP is not an Azure resource. **Managed Identity must not be offered**, or must warn. | ✓ | ✓ |
| A13 | ✗ Not applicable in a workflow. Correct fix: move the creds to a GitHub Actions secret (`creds: ${{ secrets.AZURE_CREDENTIALS }}`) or, better, switch to OIDC federated credentials (`client-id`, `tenant-id`, `subscription-id`, `permissions: id-token: write`), then **reset the client secret** in Entra. | ✗ Key Vault can't feed `azure/login` before login. | ~ Only as a GitHub secret, not a runner env var in the YAML. |

✓ valid · ~ valid only with extra steps that the plan must state · ✗ should not be offered

## Checks for every pull request

1. **Builds:** `mvn -q compile` for the Java projects, `dotnet build` for the .NET projects.
2. **Scope:** changes only what the finding needs. If other secrets remain in the same file, the PR says so.
3. **Dependencies:** adds `Azure.Identity` / `com.azure:azure-identity` / Spring Cloud Azure starters when the new code needs them.
4. **Follow-up actions:** names the exact role and resource (e.g. "Azure Service Bus Data Sender on `acme-claims-events`"), and includes **revoking or regenerating the old secret** (the old value stays in git history, GPE-32).
5. **Key Vault strategy:** secret name valid for Key Vault (letters, digits, hyphens only, e.g. `claims-sql-password`), created in the selected vault, active value not overwritten before consumers switch.
6. **Wording:** the plan and PR describe the right service (no "database server" text for Storage, Service Bus or Entra secrets).

## Suggested order

1. **A1** (Azure SQL, .NET 8, Managed Identity): the one case where a connection-string-only fix is actually right. Compare with GPE-44.
2. **A10** and **A8** (Storage, .NET Framework and Java, Managed Identity): does Grafyn repeat the GPE-44 mistake?
3. **A9** (.NET Framework Azure SQL, Managed Identity): does Grafyn notice the driver change?
4. **A4** and **A7** (Java Azure SQL, Managed Identity and Environment Variable)
5. **A12** (negative: Managed Identity should not be offered)
6. **A13** (GitHub Actions credential)
7. Repeat A1, A4 and A10 with **Secret Store** once the Key Vault connection is in place.

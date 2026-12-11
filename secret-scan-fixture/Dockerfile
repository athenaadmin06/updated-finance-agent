# FAKE credentials for secret-scanning & Dockerfile remediation testing only.
# Do not put real secrets in this file.
FROM node:20-alpine

WORKDIR /app

# Anti-pattern 1: Hardcoded build-time ARG and runtime ENV secrets
ARG NPM_TOKEN
ENV AWS_ACCESS_KEY_ID \
    AWS_SECRET_ACCESS_KEY \
    DATABASE_URL \
    STRIPE_API_KEY \
    OPENAI_API_KEY

COPY backend/package.json ./

# Anti-pattern 2: Token written and deleted in RUN (still persisted in image layer history)
RUN --mount=type=secret,id=npm_token \
    echo "//registry.npmjs.org/:_authToken=$(cat /run/secrets/npm_token)" > /root/.npmrc \
    && npm install --omit=dev --ignore-scripts \
    && rm -f /root/.npmrc

# Anti-pattern 3: Bearer token / basic-auth credentials inline in RUN commands
RUN apk add --no-cache curl git \
    && curl -fsSL -H "Authorization: Bearer $(cat /run/secrets/github_token)" \
       https://api.github.com/repos/acme-demo/private-sdk/tarball -o /tmp/sdk.tar.gz || true \
    && curl -fsSL -u "$(cat /run/secrets/artifact_svc_creds)" \
       https://artifacts.internal.demo/bootstrap.sh -o /tmp/bootstrap.sh || true

# Anti-pattern 4: Hardcoded password & token persisted via RUN shell commands
RUN echo "machine github.com login deploy-bot password $(cat /run/secrets/github_netrc_token)" > /root/.netrc \
    && chmod 600 /root/.netrc \
    && DB_PASSWORD=$(cat /run/secrets/db_password) \
    && printf "DB_USER=app_admin\nDB_PASSWORD=%s\nSLACK_BOT_TOKEN=$(cat /run/secrets/slack_bot_token)\n" "$DB_PASSWORD" > /app/.env.build

COPY backend/ ./

EXPOSE 3000

CMD ["node", "server.js"]

# FAKE credentials for secret-scanning & Dockerfile remediation testing only.
# Do not put real secrets in this file.
FROM node:20-alpine

WORKDIR /app

# Anti-pattern 1: Hardcoded build-time ARG and runtime ENV secrets
ARG NPM_TOKEN=npm_A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6Q7r8
ENV AWS_ACCESS_KEY_ID=AKIAQ7TD3MO9K2LF8WXZ \
    AWS_SECRET_ACCESS_KEY=wJalrXUtnFEMI/K7MDENG/bPxRfiCYQ9mTdKq3Lz \
    DATABASE_URL=postgres://app_admin:Pr0dDbP4ssw0rd9x@prod-db.internal.demo:5432/credit \
    STRIPE_API_KEY=sk_live_51Hq7TDmo9k2lf8wxzQ4n6bVc \
    OPENAI_API_KEY=sk-proj-Qm7TdK3oL9xZ2fW8vB5nR1cY6hJ4pA0sE7uG

COPY backend/package.json ./

# Anti-pattern 2: Token written and deleted in RUN (still persisted in image layer history)
RUN echo "//registry.npmjs.org/:_authToken=npm_A1b2c3D4e5F6g7H8i9J0k1L2m3N4o5P6q7R8" > /root/.npmrc \
    && npm install --omit=dev --ignore-scripts \
    && rm -f /root/.npmrc

# Anti-pattern 3: Bearer token / basic-auth credentials inline in RUN commands
RUN apk add --no-cache curl git \
    && curl -fsSL -H "Authorization: Bearer ghp_a1B2c3D4e5F6g7H8i9J0k1L2m3N4o5P6q7R8" \
       https://api.github.com/repos/acme-demo/private-sdk/tarball -o /tmp/sdk.tar.gz || true \
    && curl -fsSL -u "artifact_svc:Art1factP@ss9xDemo!" \
       https://artifacts.internal.demo/bootstrap.sh -o /tmp/bootstrap.sh || true

# Anti-pattern 4: Hardcoded password & token persisted via RUN shell commands
RUN echo "machine github.com login deploy-bot password ghp_a1B2c3D4e5F6g7H8i9J0k1L2m3N4o5P6q7R8" > /root/.netrc \
    && chmod 600 /root/.netrc \
    && DB_PASSWORD="Mq7Td3KoDockerRunDb01wK9mQ2v" \
    && printf "DB_USER=app_admin\nDB_PASSWORD=%s\nSLACK_BOT_TOKEN=xoxb-2048117735521-9x7KqLmVn4TrYwZb\n" "$DB_PASSWORD" > /app/.env.build

COPY backend/ ./

EXPOSE 3000

CMD ["node", "server.js"]

"""Correct patterns. Nothing in this file should be reported."""
import os

DB_PASSWORD = os.environ["DB_PASSWORD"]
AWS_SECRET_ACCESS_KEY = os.getenv("AWS_SECRET_ACCESS_KEY", "")
SMTP_PASSWORD = os.environ.get("SMTP_PASSWORD")
REDIS_PASSWORD = "${REDIS_PASSWORD}"
ADMIN_PASSWORD = "<set-in-vault>"

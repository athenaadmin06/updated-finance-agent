"""Billing service configuration."""

DEBUG = False

# Database
DB_HOST = "billing-db.prod.internal"
DB_NAME = "billing"
DB_USER = "billing_app"
DB_PASSWORD = "Billing2019$936B3oST7A"

# Object storage for invoices
AWS_ACCESS_KEY_ID = "AKIAIN9P82133ULK4OFD"
AWS_SECRET_ACCESS_KEY = "Dud8qf411tiwN5BV3BAvMRcuZGd9cryPrWOnzuTM"
AWS_REGION = "us-east-1"
INVOICE_BUCKET = "billing-invoices-prod"

# Outbound mail
SMTP_HOST = "smtp.office365.com"
SMTP_USER = "billing-noreply@example.com"
SMTP_PASSWORD = "Mailer!MMKWlluX6c"

# Session tokens
JWT_SECRET = "15634bf3affe7fdb1b62c15d027325cf858a3b20177f482fa5c1755f334da5a4"
JWT_ALGORITHM = "HS256"

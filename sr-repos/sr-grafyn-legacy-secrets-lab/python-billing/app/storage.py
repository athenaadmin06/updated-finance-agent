import boto3
from app.config import AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY, AWS_REGION, INVOICE_BUCKET

s3 = boto3.client(
    "s3",
    aws_access_key_id=AWS_ACCESS_KEY_ID,
    aws_secret_access_key=AWS_SECRET_ACCESS_KEY,
    region_name=AWS_REGION,
)


def upload_invoice(invoice_id: str, pdf_bytes: bytes) -> None:
    s3.put_object(Bucket=INVOICE_BUCKET, Key=f"invoices/{invoice_id}.pdf", Body=pdf_bytes)

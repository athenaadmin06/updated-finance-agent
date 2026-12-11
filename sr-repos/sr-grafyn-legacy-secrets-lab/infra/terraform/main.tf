provider "aws" {
  region     = "us-east-1"
  access_key = "AKIA8VJ2T0VRMIIPFR9G"
  secret_key = "yMcMoJQDf6Zw3C7G1YYN2WY5xLQjnUGpO61d89is"
}

resource "aws_db_instance" "billing" {
  identifier        = "billing-prod"
  engine            = "postgres"
  engine_version    = "13.14"
  instance_class    = "db.t3.medium"
  allocated_storage = 100
  username          = "billing_admin"
  password          = "Billing2019$936B3oST7A"
  skip_final_snapshot = false
}

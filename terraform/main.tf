# Requiere Terraform y el proveedor oficial de AWS.
terraform {
  required_version = ">= 1.5.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

# Región AWS donde se creará la tabla.
variable "aws_region" {
  description = "AWS region where the DynamoDB table will be created."
  type        = string
  default     = "us-east-1"
}

# Nombre de tabla que debe coincidir con la configuración del servicio.
variable "table_name" {
  description = "DynamoDB table name used by franquicia-service."
  type        = string
  default     = "franquicia-service-products"
}

provider "aws" {
  region = var.aws_region
}

# Tabla única: PK/SK para entidades y GSI1 para consultas por franquicia.
resource "aws_dynamodb_table" "franquicia_service_products" {
  name         = var.table_name
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "PK"
  range_key    = "SK"

  attribute {
    name = "PK"
    type = "S"
  }

  attribute {
    name = "SK"
    type = "S"
  }

  attribute {
    name = "GSI1PK"
    type = "S"
  }

  attribute {
    name = "GSI1SK"
    type = "S"
  }

  global_secondary_index {
    name            = "GSI1"
    hash_key        = "GSI1PK"
    range_key       = "GSI1SK"
    projection_type = "ALL"
  }

  tags = {
    Application = "franquicia-service"
    ManagedBy   = "Terraform"
  }
}

output "products_table_name" {
  description = "Name of the DynamoDB table."
  value       = aws_dynamodb_table.franquicia_service_products.name
}
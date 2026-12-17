variable "aws_region" {
  description = "Região da AWS. No Academy, use us-east-1."
  type        = string
  default     = "us-east-1"
}

variable "nome" {
  description = "Nome base dos recursos."
  type        = string
  default     = "oficina-auth"
}

variable "lab_role_arn" {
  description = <<-EOT
    ARN da role que a Lambda usa. No AWS Academy não é possível criar roles,
    então usamos a LabRole existente. Formato: arn:aws:iam::<conta>:role/LabRole
  EOT
  type        = string
}

variable "jar_path" {
  description = "Caminho do JAR gerado pelo build (./mvnw package)."
  type        = string
  default     = "../target/oficina-auth-function.jar"
}

variable "db_url" {
  description = "JDBC URL do PostgreSQL. Ex.: jdbc:postgresql://host:5432/oficina"
  type        = string
  sensitive   = true
}

variable "db_user" {
  description = "Usuário do banco."
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "Senha do banco. Nunca commitar; informar via terraform.tfvars (ignorado pelo Git) ou TF_VAR_db_password."
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "Segredo JWT em Base64. Precisa ser o mesmo da aplicação principal."
  type        = string
  sensitive   = true
}

variable "jwt_expiration_ms" {
  description = "Validade do token em milissegundos (padrão 1 hora)."
  type        = number
  default     = 3600000
}

variable "log_retention_dias" {
  description = "Dias de retenção dos logs no CloudWatch."
  type        = number
  default     = 7
}

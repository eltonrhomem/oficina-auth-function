output "url_login_cpf" {
  description = "URL pública para autenticar por CPF."
  value       = "${aws_apigatewayv2_api.auth.api_endpoint}/auth/cpf"
}

output "nome_funcao" {
  description = "Nome da Lambda, útil para ver logs ou testes manuais."
  value       = aws_lambda_function.auth.function_name
}

output "nome_log_group" {
  description = "Grupo de logs no CloudWatch."
  value       = aws_cloudwatch_log_group.lambda.name
}

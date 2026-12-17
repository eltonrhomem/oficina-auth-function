# ---------------------------------------------------------------
# Logs da Lambda (CloudWatch)
# A Lambda cria o grupo sozinha se ele não existir; criar aqui
# permite definir a retenção e destruir tudo junto depois.
# ---------------------------------------------------------------
resource "aws_cloudwatch_log_group" "lambda" {
  name              = "/aws/lambda/${var.nome}"
  retention_in_days = var.log_retention_dias
}

# ---------------------------------------------------------------
# Função Lambda (Java 21)
# ---------------------------------------------------------------
resource "aws_lambda_function" "auth" {
  function_name = var.nome
  role          = var.lab_role_arn

  runtime = "java21"
  handler = "br.com.fiap.oficina.auth.AuthCpfHandler::handleRequest"

  filename         = var.jar_path
  source_code_hash = filebase64sha256(var.jar_path)

  memory_size = 512
  timeout     = 15

  environment {
    variables = {
      DB_URL            = var.db_url
      DB_USER           = var.db_user
      DB_PASSWORD       = var.db_password
      JWT_SECRET        = var.jwt_secret
      JWT_EXPIRATION_MS = tostring(var.jwt_expiration_ms)
    }
  }

  depends_on = [aws_cloudwatch_log_group.lambda]
}

# ---------------------------------------------------------------
# API Gateway HTTP API
# Recebe POST /auth/cpf na internet e repassa para a Lambda.
# ---------------------------------------------------------------
resource "aws_apigatewayv2_api" "auth" {
  name          = var.nome
  protocol_type = "HTTP"
}

resource "aws_apigatewayv2_integration" "auth" {
  api_id                 = aws_apigatewayv2_api.auth.id
  integration_type       = "AWS_PROXY"
  integration_uri        = aws_lambda_function.auth.invoke_arn
  payload_format_version = "2.0"
}

resource "aws_apigatewayv2_route" "auth_cpf" {
  api_id    = aws_apigatewayv2_api.auth.id
  route_key = "POST /auth/cpf"
  target    = "integrations/${aws_apigatewayv2_integration.auth.id}"
}

resource "aws_apigatewayv2_stage" "default" {
  api_id      = aws_apigatewayv2_api.auth.id
  name        = "$default"
  auto_deploy = true
}

# Permite que o API Gateway invoque a Lambda.
resource "aws_lambda_permission" "api_gateway" {
  statement_id  = "AllowAPIGatewayInvoke"
  action        = "lambda:InvokeFunction"
  function_name = aws_lambda_function.auth.function_name
  principal     = "apigateway.amazonaws.com"
  source_arn    = "${aws_apigatewayv2_api.auth.execution_arn}/*/*"
}

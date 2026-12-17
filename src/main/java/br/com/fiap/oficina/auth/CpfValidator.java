package br.com.fiap.oficina.auth;

/**
 * Valida CPF pelos dígitos verificadores.
 * Mesma regra usada na aplicação principal (CpfCnpjValidator), restrita a CPF.
 */
public final class CpfValidator {

    private CpfValidator() {
    }

    /**
     * @param cpf CPF com ou sem máscara; caracteres não numéricos são ignorados.
     * @return true se o CPF tiver 11 dígitos e dígitos verificadores válidos.
     */
    public static boolean isValido(String cpf) {
        if (cpf == null) {
            return false;
        }

        String digitos = cpf.replaceAll("\\D", "");

        if (digitos.length() != 11 || digitos.matches("(\\d)\\1{10}")) {
            return false;
        }

        int digito1 = calcularDigito(digitos, 9, 10);
        if (digito1 != digitos.charAt(9) - '0') {
            return false;
        }

        int digito2 = calcularDigito(digitos, 10, 11);
        return digito2 == digitos.charAt(10) - '0';
    }

    private static int calcularDigito(String cpf, int tamanho, int pesoInicial) {
        int soma = 0;
        int peso = pesoInicial;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * peso--;
        }
        int resto = 11 - (soma % 11);
        return (resto == 10 || resto == 11) ? 0 : resto;
    }
}

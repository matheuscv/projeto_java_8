package br.com.crud.validation;

import java.util.regex.Pattern;

/**
 * Validação de dados com regex Java pura.
 * Substitui a implementação anterior baseada em Nashorn (removido no Java 15, JEP-372).
 */
public class NashornValidator {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    public boolean validarEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public boolean validarNome(String nome) {
        if (nome == null) return false;
        String trimmed = nome.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    public String sanitizarEntrada(String valor) {
        if (valor == null) return "";
        return valor.trim().replaceAll("[<>\"']", "");
    }
}

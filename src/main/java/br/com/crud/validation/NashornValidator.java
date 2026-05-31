package br.com.crud.validation;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

/**
 * Validação de dados via Nashorn (motor JavaScript embutido no JDK 1.8).
 *
 * Nashorn foi REMOVIDO no Java 15 (JEP 372).
 * No Java 11 foi deprecated. A partir do Java 15 não existe mais.
 *
 * Substituto moderno: GraalVM Polyglot API ou validação Java pura.
 */
@SuppressWarnings("restriction")
public class NashornValidator {

    private final Invocable invocable;

    public NashornValidator() {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("nashorn");

        if (engine == null) {
            throw new IllegalStateException(
                "[Nashorn] Motor não disponível! "
                + "Este projeto requer Java 1.8 — Nashorn foi removido no Java 15."
            );
        }

        try {
            // Scripts de validação executados no motor Nashorn
            engine.eval(
                "function validarEmail(email) {"
                + "    if (email === null || email === undefined) return false;"
                + "    var regex = /^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$/;"
                + "    return regex.test(email.trim());"
                + "}"
                + ""
                + "function validarNome(nome) {"
                + "    if (nome === null || nome === undefined) return false;"
                + "    var trimmed = nome.trim();"
                + "    return trimmed.length >= 2 && trimmed.length <= 100;"
                + "}"
                + ""
                + "function sanitizarEntrada(valor) {"
                + "    if (valor === null || valor === undefined) return '';"
                + "    return valor.trim().replace(/[<>\"']/g, '');"
                + "}"
            );
            invocable = (Invocable) engine;
            System.out.println("[Nashorn] Motor JavaScript inicializado com sucesso.");
        } catch (ScriptException e) {
            throw new RuntimeException("[Nashorn] Erro ao compilar scripts: " + e.getMessage(), e);
        }
    }

    public boolean validarEmail(String email) {
        try {
            Object resultado = invocable.invokeFunction("validarEmail", email);
            return Boolean.TRUE.equals(resultado);
        } catch (ScriptException | NoSuchMethodException e) {
            System.err.println("[Nashorn] Erro na validação de e-mail: " + e.getMessage());
            return false;
        }
    }

    public boolean validarNome(String nome) {
        try {
            Object resultado = invocable.invokeFunction("validarNome", nome);
            return Boolean.TRUE.equals(resultado);
        } catch (ScriptException | NoSuchMethodException e) {
            System.err.println("[Nashorn] Erro na validação de nome: " + e.getMessage());
            return false;
        }
    }

    public String sanitizarEntrada(String valor) {
        try {
            Object resultado = invocable.invokeFunction("sanitizarEntrada", valor);
            return resultado != null ? resultado.toString() : "";
        } catch (ScriptException | NoSuchMethodException e) {
            System.err.println("[Nashorn] Erro na sanitização: " + e.getMessage());
            return valor != null ? valor.trim() : "";
        }
    }
}

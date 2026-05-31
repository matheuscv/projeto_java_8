package br.com.crud.validation;

import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class NashornValidatorTest {

    private static NashornValidator validator;

    @BeforeClass
    public static void inicializar() {
        validator = new NashornValidator();
    }

    // ---- validarEmail ----

    @Test
    public void validarEmail_emailSimples_deveRetornarTrue() {
        assertTrue(validator.validarEmail("usuario@exemplo.com"));
    }

    @Test
    public void validarEmail_emailComSubdominio_deveRetornarTrue() {
        assertTrue(validator.validarEmail("usuario@mail.exemplo.com.br"));
    }

    @Test
    public void validarEmail_emailComCaracteresEspeciaisPermitidos_deveRetornarTrue() {
        assertTrue(validator.validarEmail("user.name+tag@sub.domain.org"));
    }

    @Test
    public void validarEmail_emailSemArroba_deveRetornarFalse() {
        assertFalse(validator.validarEmail("usuarioexemplo.com"));
    }

    @Test
    public void validarEmail_emailSemDominio_deveRetornarFalse() {
        assertFalse(validator.validarEmail("usuario@"));
    }

    @Test
    public void validarEmail_emailSemExtensao_deveRetornarFalse() {
        assertFalse(validator.validarEmail("usuario@dominio"));
    }

    @Test
    public void validarEmail_emailNulo_deveRetornarFalse() {
        assertFalse(validator.validarEmail(null));
    }

    @Test
    public void validarEmail_emailVazio_deveRetornarFalse() {
        assertFalse(validator.validarEmail(""));
    }

    @Test
    public void validarEmail_emailComEspaco_deveRetornarFalse() {
        assertFalse(validator.validarEmail("usuario @exemplo.com"));
    }

    @Test
    public void validarEmail_emailApenasEspacos_deveRetornarFalse() {
        assertFalse(validator.validarEmail("   "));
    }

    // ---- validarNome ----

    @Test
    public void validarNome_nomeValido_deveRetornarTrue() {
        assertTrue(validator.validarNome("João da Silva"));
    }

    @Test
    public void validarNome_nomeDoisCaracteres_deveRetornarTrue() {
        assertTrue(validator.validarNome("AB"));
    }

    @Test
    public void validarNome_nome100Caracteres_deveRetornarTrue() {
        String nome = repeat('A', 100);
        assertTrue(validator.validarNome(nome));
    }

    @Test
    public void validarNome_nomeUmCaracter_deveRetornarFalse() {
        assertFalse(validator.validarNome("A"));
    }

    @Test
    public void validarNome_nome101Caracteres_deveRetornarFalse() {
        String nome = repeat('A', 101);
        assertFalse(validator.validarNome(nome));
    }

    @Test
    public void validarNome_nomeNulo_deveRetornarFalse() {
        assertFalse(validator.validarNome(null));
    }

    @Test
    public void validarNome_nomeVazio_deveRetornarFalse() {
        assertFalse(validator.validarNome(""));
    }

    @Test
    public void validarNome_apenasEspacos_deveRetornarFalse() {
        assertFalse(validator.validarNome("   "));
    }

    // ---- sanitizarEntrada ----

    @Test
    public void sanitizarEntrada_valorNormal_deveRetornarSemAlteracao() {
        assertEquals("joao silva", validator.sanitizarEntrada("joao silva"));
    }

    @Test
    public void sanitizarEntrada_comEspacosExtras_deveTrimar() {
        assertEquals("joao", validator.sanitizarEntrada("  joao  "));
    }

    @Test
    public void sanitizarEntrada_comTagHtmlAbertura_deveRemoverChevrons() {
        assertEquals("script", validator.sanitizarEntrada("<script>"));
    }

    @Test
    public void sanitizarEntrada_comTagHtmlCompleta_deveRemoverChevrons() {
        String resultado = validator.sanitizarEntrada("<b>texto</b>");
        assertFalse(resultado.contains("<"));
        assertFalse(resultado.contains(">"));
        assertTrue(resultado.contains("texto"));
    }

    @Test
    public void sanitizarEntrada_comAspasDouble_deveRemover() {
        String resultado = validator.sanitizarEntrada("\"valor\"");
        assertFalse(resultado.contains("\""));
        assertTrue(resultado.contains("valor"));
    }

    @Test
    public void sanitizarEntrada_comAspasSimples_deveRemover() {
        String resultado = validator.sanitizarEntrada("'valor'");
        assertFalse(resultado.contains("'"));
        assertTrue(resultado.contains("valor"));
    }

    @Test
    public void sanitizarEntrada_nulo_deveRetornarVazio() {
        assertEquals("", validator.sanitizarEntrada(null));
    }

    @Test
    public void sanitizarEntrada_vazio_deveRetornarVazio() {
        assertEquals("", validator.sanitizarEntrada(""));
    }

    private static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}

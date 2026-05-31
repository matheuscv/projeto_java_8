package br.com.crud.model;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class ContatoTest {

    private Contato contato;

    @Before
    public void setUp() {
        contato = new Contato("João Silva", "joao@exemplo.com");
    }

    @Test
    public void construtorPadrao_deveCriarComDatasPreenchidas() {
        Contato c = new Contato();
        assertNotNull(c.getDataCriacao());
        assertNotNull(c.getDataAtualizacao());
    }

    @Test
    public void construtorComNomeEmail_devePreencherCampos() {
        assertEquals("João Silva", contato.getNome());
        assertEquals("joao@exemplo.com", contato.getEmail());
        assertNotNull(contato.getDataCriacao());
        assertNotNull(contato.getDataAtualizacao());
    }

    @Test
    public void construtorPadrao_idDeveSerZero() {
        Contato c = new Contato();
        assertEquals(0, c.getId());
    }

    @Test
    public void setId_deveAtualizarId() {
        contato.setId(42);
        assertEquals(42, contato.getId());
    }

    @Test
    public void setNome_deveAtualizarNome() {
        contato.setNome("Maria Aparecida");
        assertEquals("Maria Aparecida", contato.getNome());
    }

    @Test
    public void setNome_comNull_deveAceitarNull() {
        contato.setNome(null);
        assertNull(contato.getNome());
    }

    @Test
    public void setEmail_deveAtualizarEmail() {
        contato.setEmail("maria@teste.com");
        assertEquals("maria@teste.com", contato.getEmail());
    }

    @Test
    public void setDataCriacao_deveAtualizarData() {
        Date data = new Date(1_000_000L);
        contato.setDataCriacao(data);
        assertEquals(data, contato.getDataCriacao());
    }

    @Test
    public void setDataCriacao_comNull_deveAceitarNull() {
        contato.setDataCriacao(null);
        assertNull(contato.getDataCriacao());
    }

    @Test
    public void setDataAtualizacao_deveAtualizarCalendario() {
        Calendar cal = new GregorianCalendar(2024, Calendar.JUNE, 15);
        contato.setDataAtualizacao(cal);
        assertEquals(cal, contato.getDataAtualizacao());
    }

    @Test
    public void atualizarDataModificacao_deveAtualizarCalendario() {
        long antes = System.currentTimeMillis();
        contato.atualizarDataModificacao();
        assertNotNull(contato.getDataAtualizacao());
        assertTrue(contato.getDataAtualizacao().getTimeInMillis() >= antes);
    }

    @Test
    public void atualizarDataModificacao_deveSubstituirCalendarioAnterior() {
        Calendar calAntigo = new GregorianCalendar(2000, Calendar.JANUARY, 1);
        contato.setDataAtualizacao(calAntigo);
        contato.atualizarDataModificacao();
        assertNotEquals(calAntigo, contato.getDataAtualizacao());
    }

    @Test
    public void toString_deveConterIdNomeEmail() {
        contato.setId(7);
        String s = contato.toString();
        assertTrue(s.contains("7"));
        assertTrue(s.contains("João Silva"));
        assertTrue(s.contains("joao@exemplo.com"));
    }

    @Test
    public void toString_formatoEsperado() {
        contato.setId(1);
        String s = contato.toString();
        assertTrue(s.startsWith("Contato{"));
        assertTrue(s.contains("id=1"));
        assertTrue(s.contains("nome='João Silva'"));
        assertTrue(s.contains("email='joao@exemplo.com'"));
    }
}

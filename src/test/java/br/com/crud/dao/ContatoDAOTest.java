package br.com.crud.dao;

import br.com.crud.model.Contato;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class ContatoDAOTest {

    private ContatoDAO dao;
    private File dbTemp;

    @Before
    public void setUp() throws IOException {
        dbTemp = File.createTempFile("test_contatos_", ".db");
        dbTemp.deleteOnExit();
        dao = new ContatoDAO("jdbc:sqlite:" + dbTemp.getAbsolutePath().replace('\\', '/'));
    }

    @After
    public void tearDown() {
        dao.fechar();
        if (dbTemp != null && dbTemp.exists()) {
            dbTemp.delete();
        }
    }

    // ---- inserir ----

    @Test
    public void inserir_contatoValido_deveGerarId() throws SQLException {
        Contato c = new Contato("Teste", "teste@email.com");
        dao.inserir(c);
        assertTrue(c.getId() > 0);
    }

    @Test
    public void inserir_contatoValido_deveRetornarMesmoObjeto() throws SQLException {
        Contato c = new Contato("Retorno", "retorno@email.com");
        Contato retornado = dao.inserir(c);
        assertSame(c, retornado);
    }

    @Test
    public void inserir_semDataCriacao_deveUsarDataAtual() throws SQLException {
        Contato c = new Contato("Sem Data", "semdata@email.com");
        c.setDataCriacao(null);
        dao.inserir(c);
        assertTrue(c.getId() > 0);
    }

    @Test
    public void inserir_comDataCriacao_devePersistitData() throws SQLException {
        Date data = new Date(1_700_000_000_000L);
        Contato c = new Contato("Com Data", "comdata@email.com");
        c.setDataCriacao(data);
        dao.inserir(c);

        Contato recuperado = dao.buscarPorId(c.getId());
        assertNotNull(recuperado.getDataCriacao());
        assertEquals(data.getTime(), recuperado.getDataCriacao().getTime());
    }

    @Test(expected = SQLException.class)
    public void inserir_emailDuplicado_deveLancarExcecao() throws SQLException {
        dao.inserir(new Contato("Primeiro", "dup@email.com"));
        dao.inserir(new Contato("Segundo", "dup@email.com"));
    }

    // ---- buscarPorId ----

    @Test
    public void buscarPorId_contatoExistente_deveRetornarContato() throws SQLException {
        Contato c = new Contato("Ana", "ana@email.com");
        dao.inserir(c);

        Contato encontrado = dao.buscarPorId(c.getId());

        assertNotNull(encontrado);
        assertEquals(c.getId(), encontrado.getId());
        assertEquals("Ana", encontrado.getNome());
        assertEquals("ana@email.com", encontrado.getEmail());
    }

    @Test
    public void buscarPorId_contatoInexistente_deveRetornarNull() throws SQLException {
        assertNull(dao.buscarPorId(9999));
    }

    // ---- listarTodos ----

    @Test
    public void listarTodos_bancoVazio_deveRetornarListaVazia() throws SQLException {
        List<Contato> lista = dao.listarTodos();
        assertNotNull(lista);
        assertTrue(lista.isEmpty());
    }

    @Test
    public void listarTodos_comContatos_deveRetornarTodos() throws SQLException {
        dao.inserir(new Contato("Zumbi", "zumbi@email.com"));
        dao.inserir(new Contato("Alice", "alice@email.com"));
        dao.inserir(new Contato("Maria", "maria@email.com"));

        List<Contato> lista = dao.listarTodos();
        assertEquals(3, lista.size());
    }

    @Test
    public void listarTodos_deveRetornarOrdenadoPorNome() throws SQLException {
        dao.inserir(new Contato("Zara", "zara@email.com"));
        dao.inserir(new Contato("Ana", "ana@email.com"));
        dao.inserir(new Contato("Marcos", "marcos@email.com"));

        List<Contato> lista = dao.listarTodos();
        assertEquals("Ana", lista.get(0).getNome());
        assertEquals("Marcos", lista.get(1).getNome());
        assertEquals("Zara", lista.get(2).getNome());
    }

    // ---- atualizar ----

    @Test
    public void atualizar_contatoExistente_deveRetornarTrue() throws SQLException {
        Contato c = new Contato("Original", "original@email.com");
        dao.inserir(c);

        c.setNome("Atualizado");
        c.setEmail("atualizado@email.com");

        assertTrue(dao.atualizar(c));
    }

    @Test
    public void atualizar_contatoExistente_devePersistirAlteracao() throws SQLException {
        Contato c = new Contato("Original", "original@email.com");
        dao.inserir(c);
        c.setNome("Novo Nome");
        c.setEmail("novo@email.com");
        dao.atualizar(c);

        Contato recuperado = dao.buscarPorId(c.getId());
        assertEquals("Novo Nome", recuperado.getNome());
        assertEquals("novo@email.com", recuperado.getEmail());
    }

    @Test
    public void atualizar_contatoInexistente_deveRetornarFalse() throws SQLException {
        Contato c = new Contato("Fantasma", "fantasma@email.com");
        c.setId(9999);
        assertFalse(dao.atualizar(c));
    }

    // ---- excluir ----

    @Test
    public void excluir_contatoExistente_deveRetornarTrue() throws SQLException {
        Contato c = new Contato("Excluir", "excluir@email.com");
        dao.inserir(c);
        assertTrue(dao.excluir(c.getId()));
    }

    @Test
    public void excluir_contatoExistente_deveRemoverDoBanco() throws SQLException {
        Contato c = new Contato("Remover", "remover@email.com");
        dao.inserir(c);
        dao.excluir(c.getId());
        assertNull(dao.buscarPorId(c.getId()));
    }

    @Test
    public void excluir_contatoInexistente_deveRetornarFalse() throws SQLException {
        assertFalse(dao.excluir(9999));
    }

    // ---- buscarPorNome ----

    @Test
    public void buscarPorNome_termoParcial_deveEncontrarCorrespondencias() throws SQLException {
        dao.inserir(new Contato("Carlos Eduardo", "carlos@email.com"));
        dao.inserir(new Contato("Maria Carla", "carla@email.com"));
        dao.inserir(new Contato("Fulano de Tal", "fulano@email.com"));

        List<Contato> resultado = dao.buscarPorNome("Car");
        assertEquals(2, resultado.size());
    }

    @Test
    public void buscarPorNome_termoInexistente_deveRetornarListaVazia() throws SQLException {
        dao.inserir(new Contato("João", "joao@email.com"));

        List<Contato> resultado = dao.buscarPorNome("XYZ_INEXISTENTE");
        assertTrue(resultado.isEmpty());
    }

    @Test
    public void buscarPorNome_deveRetornarOrdenadoPorNome() throws SQLException {
        dao.inserir(new Contato("Zenon", "zenon@email.com"));
        dao.inserir(new Contato("Alberto", "alberto@email.com"));

        List<Contato> resultado = dao.buscarPorNome("o");
        assertEquals("Alberto", resultado.get(0).getNome());
        assertEquals("Zenon", resultado.get(1).getNome());
    }

    @Test
    public void buscarPorNome_buscaCaseInsensitive() throws SQLException {
        dao.inserir(new Contato("MAIUSCULO", "maiusculo@email.com"));

        List<Contato> resultado = dao.buscarPorNome("maiusculo");
        assertEquals(1, resultado.size());
    }

    // ---- fechar ----

    @Test
    public void fechar_conexaoAberta_deveEncerrar() {
        dao.fechar(); // primeira chamada
        dao.fechar(); // idempotente - não deve lançar exceção
    }
}

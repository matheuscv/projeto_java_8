package br.com.crud.service;

import br.com.crud.dao.ContatoDAO;
import br.com.crud.model.Contato;
import br.com.crud.validation.NashornValidator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("deprecation")
public class ContatoServiceTest {

    private ContatoDAO dao;
    private NashornValidator validator;
    private ContatoService service;

    @Before
    public void setUp() {
        dao = mock(ContatoDAO.class);
        validator = mock(NashornValidator.class);
        service = new ContatoService(dao, validator);

        when(validator.sanitizarEntrada(anyString())).thenAnswer(new Answer<String>() {
            @Override
            public String answer(InvocationOnMock inv) {
                return (String) inv.getArgument(0);
            }
        });
    }

    // ---- incluir ----

    @Test
    public void incluir_dadosValidos_deveRetornarContatoComId() throws SQLException {
        when(validator.validarNome("João")).thenReturn(true);
        when(validator.validarEmail("joao@email.com")).thenReturn(true);
        when(dao.inserir(any(Contato.class))).thenAnswer(new Answer<Contato>() {
            @Override
            public Contato answer(InvocationOnMock inv) {
                Contato c = inv.getArgument(0);
                c.setId(1);
                return c;
            }
        });

        Contato resultado = service.incluir("João", "joao@email.com");

        assertNotNull(resultado);
        assertEquals("João", resultado.getNome());
        assertEquals("joao@email.com", resultado.getEmail());
        verify(dao).inserir(any(Contato.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_nomeVazio_deveLancarIllegalArgumentException() throws SQLException {
        service.incluir("", "joao@email.com");
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_nomeApenasEspacos_deveLancarIllegalArgumentException() throws SQLException {
        service.incluir("   ", "joao@email.com");
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_emailVazio_deveLancarIllegalArgumentException() throws SQLException {
        when(validator.validarNome("João")).thenReturn(true);
        service.incluir("João", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_emailApenasEspacos_deveLancarIllegalArgumentException() throws SQLException {
        when(validator.validarNome("João")).thenReturn(true);
        service.incluir("João", "   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_nomeInvalido_deveLancarIllegalArgumentException() throws SQLException {
        when(validator.validarNome("X")).thenReturn(false);
        service.incluir("X", "joao@email.com");
    }

    @Test(expected = IllegalArgumentException.class)
    public void incluir_emailInvalido_deveLancarIllegalArgumentException() throws SQLException {
        when(validator.validarNome("João")).thenReturn(true);
        when(validator.validarEmail("invalido")).thenReturn(false);
        service.incluir("João", "invalido");
    }

    @Test
    public void incluir_deveNotificarObservadores() throws SQLException {
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);
        when(dao.inserir(any(Contato.class))).thenAnswer(new Answer<Contato>() {
            @Override
            public Contato answer(InvocationOnMock inv) {
                Contato c = inv.getArgument(0);
                c.setId(5);
                return c;
            }
        });

        Observer observer = mock(Observer.class);
        service.addObserver(observer);
        service.incluir("João", "joao@email.com");

        verify(observer).update(eq(service), eq("INCLUIDO:5"));
    }

    @Test
    public void incluir_deveSanitizarEntradas() throws SQLException {
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);
        when(dao.inserir(any(Contato.class))).thenAnswer(new Answer<Contato>() {
            @Override
            public Contato answer(InvocationOnMock inv) { return inv.getArgument(0); }
        });

        service.incluir("  João  ", "  joao@email.com  ");

        verify(validator).sanitizarEntrada("  João  ");
        verify(validator).sanitizarEntrada("  joao@email.com  ");
    }

    // ---- alterar ----

    @Test
    public void alterar_contatoExistente_deveRetornarTrue() throws SQLException {
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(dao.buscarPorId(1)).thenReturn(existente);
        when(validator.validarNome("Maria")).thenReturn(true);
        when(validator.validarEmail("maria@email.com")).thenReturn(true);
        when(dao.atualizar(any(Contato.class))).thenReturn(true);

        assertTrue(service.alterar(1, "Maria", "maria@email.com"));
    }

    @Test
    public void alterar_contatoExistente_deveAtualizarCampos() throws SQLException {
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(dao.buscarPorId(1)).thenReturn(existente);
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);
        when(dao.atualizar(any(Contato.class))).thenReturn(true);

        service.alterar(1, "Maria", "maria@email.com");

        verify(dao).atualizar(argThat(c -> "Maria".equals(c.getNome()) && "maria@email.com".equals(c.getEmail())));
    }

    @Test
    public void alterar_contatoExistente_deveAtualizarDataModificacao() throws SQLException {
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(dao.buscarPorId(1)).thenReturn(existente);
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);
        when(dao.atualizar(any(Contato.class))).thenReturn(true);

        long antes = System.currentTimeMillis();
        service.alterar(1, "Maria", "maria@email.com");

        assertTrue(existente.getDataAtualizacao().getTimeInMillis() >= antes);
    }

    @Test
    public void alterar_contatoInexistente_deveRetornarFalse() throws SQLException {
        when(dao.buscarPorId(99)).thenReturn(null);
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);

        assertFalse(service.alterar(99, "Teste", "teste@email.com"));
        verify(dao, never()).atualizar(any());
    }

    @Test
    public void alterar_contatoInexistente_naoDeveNotificar() throws SQLException {
        when(dao.buscarPorId(99)).thenReturn(null);
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);

        Observer observer = mock(Observer.class);
        service.addObserver(observer);
        service.alterar(99, "Teste", "teste@email.com");

        verify(observer, never()).update(any(Observable.class), any());
    }

    @Test
    public void alterar_sucesso_deveNotificarObservadores() throws SQLException {
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(2);
        when(dao.buscarPorId(2)).thenReturn(existente);
        when(validator.validarNome(anyString())).thenReturn(true);
        when(validator.validarEmail(anyString())).thenReturn(true);
        when(dao.atualizar(any(Contato.class))).thenReturn(true);

        Observer observer = mock(Observer.class);
        service.addObserver(observer);
        service.alterar(2, "Maria", "maria@email.com");

        verify(observer).update(eq(service), eq("ALTERADO:2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void alterar_nomeInvalido_deveLancarExcecao() throws SQLException {
        when(validator.validarNome("X")).thenReturn(false);
        service.alterar(1, "X", "email@email.com");
    }

    // ---- excluir ----

    @Test
    public void excluir_contatoExistente_deveRetornarTrue() throws SQLException {
        when(dao.excluir(1)).thenReturn(true);
        assertTrue(service.excluir(1));
    }

    @Test
    public void excluir_contatoInexistente_deveRetornarFalse() throws SQLException {
        when(dao.excluir(99)).thenReturn(false);
        assertFalse(service.excluir(99));
    }

    @Test
    public void excluir_sucesso_deveNotificarObservadores() throws SQLException {
        when(dao.excluir(3)).thenReturn(true);
        Observer observer = mock(Observer.class);
        service.addObserver(observer);

        service.excluir(3);

        verify(observer).update(eq(service), eq("EXCLUIDO:3"));
    }

    @Test
    public void excluir_contatoInexistente_naoDeveNotificar() throws SQLException {
        when(dao.excluir(99)).thenReturn(false);
        Observer observer = mock(Observer.class);
        service.addObserver(observer);

        service.excluir(99);

        verify(observer, never()).update(any(Observable.class), any());
    }

    // ---- listarTodos ----

    @Test
    public void listarTodos_deveDelegarAoDAO() throws SQLException {
        List<Contato> lista = Arrays.asList(new Contato("Ana", "ana@b.com"));
        when(dao.listarTodos()).thenReturn(lista);

        assertEquals(lista, service.listarTodos());
        verify(dao).listarTodos();
    }

    @Test
    public void listarTodos_bancoVazio_deveRetornarListaVazia() throws SQLException {
        when(dao.listarTodos()).thenReturn(Collections.<Contato>emptyList());

        List<Contato> resultado = service.listarTodos();
        assertTrue(resultado.isEmpty());
    }

    // ---- buscarPorNome ----

    @Test
    public void buscarPorNome_deveDelegarAoDAO() throws SQLException {
        List<Contato> lista = Arrays.asList(new Contato("Ana", "ana@b.com"));
        when(dao.buscarPorNome("Ana")).thenReturn(lista);

        assertEquals(lista, service.buscarPorNome("Ana"));
        verify(dao).buscarPorNome("Ana");
    }

    // ---- buscarPorId ----

    @Test
    public void buscarPorId_deveDelegarAoDAO() throws SQLException {
        Contato c = new Contato("X", "x@b.com");
        c.setId(7);
        when(dao.buscarPorId(7)).thenReturn(c);

        assertEquals(c, service.buscarPorId(7));
        verify(dao).buscarPorId(7);
    }

    @Test
    public void buscarPorId_inexistente_deveRetornarNull() throws SQLException {
        when(dao.buscarPorId(999)).thenReturn(null);
        assertNull(service.buscarPorId(999));
    }
}

package br.com.crud.ui;

import br.com.crud.export.XmlExporter;
import br.com.crud.model.Contato;
import br.com.crud.service.ContatoService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.xml.bind.JAXBException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Observable;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("deprecation")
public class ConsoleMenuTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @Before
    public void setUp() {
        originalIn = System.in;
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @After
    public void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private ConsoleMenu criarMenu(ContatoService service, XmlExporter exporter, String entradas) throws Exception {
        System.setIn(new ByteArrayInputStream(entradas.getBytes("UTF-8")));
        return new ConsoleMenu(service, exporter);
    }

    private String saida() {
        return capturedOut.toString();
    }

    // ---- update (Observer) ----

    @Test
    public void update_deveExibirNotificacaoNoConsole() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        ConsoleMenu menu = criarMenu(service, exporter, "0\n");

        menu.update(new Observable(), "EVENTO_TESTE_OBSERVER");

        assertTrue(saida().contains("EVENTO_TESTE_OBSERVER"));
    }

    @Test
    public void update_deveExibirPrefixoObserver() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        ConsoleMenu menu = criarMenu(service, exporter, "0\n");

        menu.update(new Observable(), "INCLUIDO:1");

        assertTrue(saida().contains("[Observer]"));
    }

    // ---- iniciar: opção 0 (sair) ----

    @Test
    public void iniciar_opcaoSair_deveEncerrarSemErro() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        ConsoleMenu menu = criarMenu(service, exporter, "0\n");

        menu.iniciar();

        assertTrue(saida().contains("Até logo"));
    }

    // ---- iniciar: opção inválida ----

    @Test
    public void iniciar_opcaoInvalida_deveExibirMensagemErro() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        ConsoleMenu menu = criarMenu(service, exporter, "99\n0\n");

        menu.iniciar();

        assertTrue(saida().contains("Opção inválida"));
    }

    @Test
    public void iniciar_entradaNaoNumerica_deveRepetirPrompt() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        ConsoleMenu menu = criarMenu(service, exporter, "abc\n0\n");

        menu.iniciar();

        assertTrue(saida().contains("número inteiro"));
    }

    // ---- opção 1: listar ----

    @Test
    public void iniciar_opcao1_listarVazio_deveInformarSemContatos() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.listarTodos()).thenReturn(Collections.<Contato>emptyList());

        ConsoleMenu menu = criarMenu(service, exporter, "1\n0\n");
        menu.iniciar();

        verify(service).listarTodos();
        assertTrue(saida().contains("Nenhum contato"));
    }

    @Test
    public void iniciar_opcao1_listarComContatos_deveExibirLista() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Ana", "ana@email.com");
        c.setId(1);
        when(service.listarTodos()).thenReturn(Arrays.asList(c));

        ConsoleMenu menu = criarMenu(service, exporter, "1\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("Ana"));
        assertTrue(saida().contains("ana@email.com"));
    }

    @Test
    public void iniciar_opcao1_listarComDataNula_deveExibirTraco() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Sem Data", "semdata@email.com");
        c.setId(1);
        c.setDataCriacao(null);
        when(service.listarTodos()).thenReturn(Arrays.asList(c));

        ConsoleMenu menu = criarMenu(service, exporter, "1\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("-"));
    }

    @Test
    public void iniciar_opcao1_erroSQL_deveExibirMensagemErro() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.listarTodos()).thenThrow(new SQLException("erro simulado"));

        ConsoleMenu menu = criarMenu(service, exporter, "1\n0\n");
        menu.iniciar();

        // Sem exceção propagada - erro é capturado e impresso em stderr
        verify(service).listarTodos();
    }

    // ---- opção 2: incluir ----

    @Test
    public void iniciar_opcao2_incluirSucesso_deveExibirId() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato incluido = new Contato("Bob", "bob@email.com");
        incluido.setId(10);
        when(service.incluir("Bob", "bob@email.com")).thenReturn(incluido);

        ConsoleMenu menu = criarMenu(service, exporter, "2\nBob\nbob@email.com\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("10"));
    }

    @Test
    public void iniciar_opcao2_incluirErroValidacao_deveExibirMensagem() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.incluir(anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Nome inválido"));

        ConsoleMenu menu = criarMenu(service, exporter, "2\nX\nx@x.com\n0\n");
        menu.iniciar();

        verify(service).incluir("X", "x@x.com");
    }

    @Test
    public void iniciar_opcao2_incluirErroSQL_deveNaoPropagar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.incluir(anyString(), anyString())).thenThrow(new SQLException("db error"));

        ConsoleMenu menu = criarMenu(service, exporter, "2\nJoao\njoao@x.com\n0\n");
        menu.iniciar();

        verify(service).incluir("Joao", "joao@x.com");
    }

    // ---- opção 3: alterar ----

    @Test
    public void iniciar_opcao3_alterarContatoNaoEncontrado_deveInformar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.buscarPorId(999)).thenReturn(null);

        ConsoleMenu menu = criarMenu(service, exporter, "3\n999\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("não encontrado"));
    }

    @Test
    public void iniciar_opcao3_alterarSucesso_deveConfirmar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(service.buscarPorId(1)).thenReturn(existente);
        when(service.alterar(eq(1), anyString(), anyString())).thenReturn(true);

        ConsoleMenu menu = criarMenu(service, exporter, "3\n1\nMaria\nmaria@email.com\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("sucesso"));
    }

    @Test
    public void iniciar_opcao3_alterarMantendoValoresVazios_deveUsarValoresAtuais() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(service.buscarPorId(1)).thenReturn(existente);
        when(service.alterar(eq(1), anyString(), anyString())).thenReturn(true);

        // Enter vazios para manter valores atuais
        ConsoleMenu menu = criarMenu(service, exporter, "3\n1\n\n\n0\n");
        menu.iniciar();

        verify(service).alterar(1, "João", "joao@email.com");
    }

    @Test
    public void iniciar_opcao3_alterarFalha_deveExibirFalha() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(service.buscarPorId(1)).thenReturn(existente);
        when(service.alterar(eq(1), anyString(), anyString())).thenReturn(false);

        ConsoleMenu menu = criarMenu(service, exporter, "3\n1\nMaria\nmaria@email.com\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("Falha"));
    }

    @Test
    public void iniciar_opcao3_erroValidacao_deveExibirMensagem() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato existente = new Contato("João", "joao@email.com");
        existente.setId(1);
        when(service.buscarPorId(1)).thenReturn(existente);
        when(service.alterar(anyInt(), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("inválido"));

        ConsoleMenu menu = criarMenu(service, exporter, "3\n1\nX\nx\n0\n");
        menu.iniciar();

        verify(service).alterar(eq(1), anyString(), anyString());
    }

    // ---- opção 4: excluir ----

    @Test
    public void iniciar_opcao4_excluirConfirmado_deveExcluir() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.excluir(1)).thenReturn(true);

        ConsoleMenu menu = criarMenu(service, exporter, "4\n1\ns\n0\n");
        menu.iniciar();

        verify(service).excluir(1);
        assertTrue(saida().contains("excluído"));
    }

    @Test
    public void iniciar_opcao4_excluirCancelado_naoDeveExcluir() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);

        ConsoleMenu menu = criarMenu(service, exporter, "4\n1\nn\n0\n");
        menu.iniciar();

        verify(service, never()).excluir(anyInt());
        assertTrue(saida().contains("cancelada"));
    }

    @Test
    public void iniciar_opcao4_excluirNaoEncontrado_deveInformar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.excluir(99)).thenReturn(false);

        ConsoleMenu menu = criarMenu(service, exporter, "4\n99\ns\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("não encontrado"));
    }

    // ---- opção 5: buscar por nome ----

    @Test
    public void iniciar_opcao5_buscarComResultado_deveExibirContatos() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Ana", "ana@email.com");
        c.setId(1);
        when(service.buscarPorNome("Ana")).thenReturn(Arrays.asList(c));

        ConsoleMenu menu = criarMenu(service, exporter, "5\nAna\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("Ana"));
    }

    @Test
    public void iniciar_opcao5_buscarSemResultado_deveInformar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.buscarPorNome("XYZ")).thenReturn(Collections.<Contato>emptyList());

        ConsoleMenu menu = criarMenu(service, exporter, "5\nXYZ\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("Nenhum contato encontrado"));
    }

    // ---- opção 6: exportar XML ----

    @Test
    public void iniciar_opcao6_exportarComContatos_deveExportar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Ana", "ana@email.com");
        when(service.listarTodos()).thenReturn(Arrays.asList(c));

        ConsoleMenu menu = criarMenu(service, exporter, "6\ncontatos_test.xml\n0\n");
        menu.iniciar();

        verify(exporter).exportar(anyList(), eq("contatos_test.xml"));
    }

    @Test
    public void iniciar_opcao6_exportarNomeVazio_deveUsarPadrao() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Ana", "ana@email.com");
        when(service.listarTodos()).thenReturn(Arrays.asList(c));

        // Enter vazio -> usa "contatos.xml"
        ConsoleMenu menu = criarMenu(service, exporter, "6\n\n0\n");
        menu.iniciar();

        verify(exporter).exportar(anyList(), eq("contatos.xml"));
    }

    @Test
    public void iniciar_opcao6_exportarSemContatos_naoDeveExportar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(service.listarTodos()).thenReturn(Collections.<Contato>emptyList());

        ConsoleMenu menu = criarMenu(service, exporter, "6\narquivo.xml\n0\n");
        menu.iniciar();

        verify(exporter, never()).exportar(anyList(), anyString());
        assertTrue(saida().contains("Nenhum contato para exportar"));
    }

    @Test
    public void iniciar_opcao6_erroJAXB_deveExibirMensagem() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Ana", "ana@email.com");
        when(service.listarTodos()).thenReturn(Arrays.asList(c));
        doThrow(new JAXBException("erro jaxb")).when(exporter).exportar(anyList(), anyString());

        ConsoleMenu menu = criarMenu(service, exporter, "6\narquivo.xml\n0\n");
        menu.iniciar();

        verify(exporter).exportar(anyList(), anyString());
    }

    // ---- opção 7: importar XML ----

    @Test
    public void iniciar_opcao7_importarArquivoValido_deveInserirContatos() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("Importado", "importado@email.com");
        when(exporter.importar("import.xml")).thenReturn(Arrays.asList(c));
        when(service.incluir(anyString(), anyString())).thenAnswer(new Answer<Contato>() {
            @Override
            public Contato answer(InvocationOnMock inv) {
                return new Contato(inv.getArgument(0), inv.getArgument(1));
            }
        });

        ConsoleMenu menu = criarMenu(service, exporter, "7\nimport.xml\n0\n");
        menu.iniciar();

        verify(service).incluir("Importado", "importado@email.com");
        assertTrue(saida().contains("1 contato(s) inseridos"));
    }

    @Test
    public void iniciar_opcao7_importarNomeVazio_deveUsarPadrao() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(exporter.importar("contatos.xml")).thenReturn(Collections.<Contato>emptyList());

        ConsoleMenu menu = criarMenu(service, exporter, "7\n\n0\n");
        menu.iniciar();

        verify(exporter).importar("contatos.xml");
    }

    @Test
    public void iniciar_opcao7_importarArquivoInexistente_deveExibirMensagem() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        when(exporter.importar(anyString()))
                .thenThrow(new IllegalArgumentException("Arquivo não encontrado"));

        ConsoleMenu menu = criarMenu(service, exporter, "7\nnaoexiste.xml\n0\n");
        menu.iniciar();

        verify(exporter).importar("naoexiste.xml");
    }

    @Test
    public void iniciar_opcao7_importarContatoComErroValidacao_devePularEContinuar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato invalido = new Contato("X", "invalido");
        Contato valido = new Contato("Valido", "valido@email.com");
        when(exporter.importar("import.xml")).thenReturn(Arrays.asList(invalido, valido));
        when(service.incluir("X", "invalido"))
                .thenThrow(new IllegalArgumentException("email inválido"));
        when(service.incluir("Valido", "valido@email.com"))
                .thenReturn(new Contato("Valido", "valido@email.com"));

        ConsoleMenu menu = criarMenu(service, exporter, "7\nimport.xml\n0\n");
        menu.iniciar();

        verify(service).incluir("X", "invalido");
        verify(service).incluir("Valido", "valido@email.com");
        assertTrue(saida().contains("1 contato(s) inseridos"));
    }

    @Test
    public void iniciar_opcao7_erroSQLNoImport_devePularEContinuar() throws Exception {
        ContatoService service = mock(ContatoService.class);
        XmlExporter exporter = mock(XmlExporter.class);
        Contato c = new Contato("DB Erro", "dberro@email.com");
        when(exporter.importar("import.xml")).thenReturn(Arrays.asList(c));
        when(service.incluir(anyString(), anyString())).thenThrow(new SQLException("db error"));

        ConsoleMenu menu = criarMenu(service, exporter, "7\nimport.xml\n0\n");
        menu.iniciar();

        assertTrue(saida().contains("0 contato(s) inseridos"));
    }
}

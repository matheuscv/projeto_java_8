package br.com.crud.export;

import br.com.crud.model.Contato;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import jakarta.xml.bind.JAXBException;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class XmlExporterTest {

    private XmlExporter exporter;
    private File arquivoTemp;

    @Before
    public void setUp() throws Exception {
        exporter = new XmlExporter();
        arquivoTemp = File.createTempFile("contatos_test_", ".xml");
        arquivoTemp.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (arquivoTemp != null && arquivoTemp.exists()) {
            arquivoTemp.delete();
        }
    }

    // ---- exportar ----

    @Test
    public void exportar_listaComUmContato_deveCriarArquivoNaoVazio() throws JAXBException {
        Contato c = new Contato("João", "joao@email.com");
        c.setId(1);

        exporter.exportar(Arrays.asList(c), arquivoTemp.getAbsolutePath());

        assertTrue(arquivoTemp.exists());
        assertTrue(arquivoTemp.length() > 0);
    }

    @Test
    public void exportar_listaComMultiplosContatos_deveCriarArquivo() throws JAXBException {
        Contato c1 = new Contato("Ana", "ana@email.com");
        Contato c2 = new Contato("Bob", "bob@email.com");
        Contato c3 = new Contato("Carlos", "carlos@email.com");

        exporter.exportar(Arrays.asList(c1, c2, c3), arquivoTemp.getAbsolutePath());

        assertTrue(arquivoTemp.exists());
        assertTrue(arquivoTemp.length() > 0);
    }

    @Test
    public void exportar_listaVazia_deveCriarArquivoValido() throws JAXBException {
        exporter.exportar(Collections.<Contato>emptyList(), arquivoTemp.getAbsolutePath());
        assertTrue(arquivoTemp.exists());
    }

    // ---- importar ----

    @Test
    public void importar_arquivoComUmContato_deveRetornarUmContato() throws JAXBException {
        Contato c = new Contato("Maria", "maria@email.com");
        exporter.exportar(Arrays.asList(c), arquivoTemp.getAbsolutePath());

        List<Contato> importados = exporter.importar(arquivoTemp.getAbsolutePath());

        assertNotNull(importados);
        assertEquals(1, importados.size());
    }

    @Test
    public void importar_arquivoComMultiplosContatos_deveRetornarTodos() throws JAXBException {
        Contato c1 = new Contato("Ana", "ana@email.com");
        Contato c2 = new Contato("Bob", "bob@email.com");
        exporter.exportar(Arrays.asList(c1, c2), arquivoTemp.getAbsolutePath());

        List<Contato> importados = exporter.importar(arquivoTemp.getAbsolutePath());

        assertEquals(2, importados.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void importar_arquivoInexistente_deveLancarIllegalArgumentException() throws JAXBException {
        exporter.importar("/caminho/que/nao/existe/arquivo_xyz.xml");
    }

    // ---- ciclo exportar/importar ----

    @Test
    public void cicloExportarImportar_deveManterdadosNome() throws JAXBException {
        Contato original = new Contato("Maria Teste", "mariateste@email.com");
        exporter.exportar(Arrays.asList(original), arquivoTemp.getAbsolutePath());

        List<Contato> importados = exporter.importar(arquivoTemp.getAbsolutePath());

        assertEquals("Maria Teste", importados.get(0).getNome());
    }

    @Test
    public void cicloExportarImportar_deveManterdadosEmail() throws JAXBException {
        Contato original = new Contato("Ciclo", "ciclo@email.com");
        exporter.exportar(Arrays.asList(original), arquivoTemp.getAbsolutePath());

        List<Contato> importados = exporter.importar(arquivoTemp.getAbsolutePath());

        assertEquals("ciclo@email.com", importados.get(0).getEmail());
    }

    @Test
    public void cicloExportarImportar_comDataCriacao_deveManterId() throws JAXBException {
        Contato original = new Contato("ID Teste", "idteste@email.com");
        original.setId(42);
        exporter.exportar(Arrays.asList(original), arquivoTemp.getAbsolutePath());

        List<Contato> importados = exporter.importar(arquivoTemp.getAbsolutePath());

        assertEquals(42, importados.get(0).getId());
    }

    @Test
    public void exportarImportar_variasVezes_deveManterIntegridade() throws JAXBException {
        Contato c1 = new Contato("Primeiro", "primeiro@email.com");
        Contato c2 = new Contato("Segundo", "segundo@email.com");
        exporter.exportar(Arrays.asList(c1, c2), arquivoTemp.getAbsolutePath());

        List<Contato> round1 = exporter.importar(arquivoTemp.getAbsolutePath());
        exporter.exportar(round1, arquivoTemp.getAbsolutePath());
        List<Contato> round2 = exporter.importar(arquivoTemp.getAbsolutePath());

        assertEquals(2, round2.size());
    }
}

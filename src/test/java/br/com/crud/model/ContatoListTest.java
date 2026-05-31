package br.com.crud.model;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ContatoListTest {

    @Test
    public void construtorPadrao_deveCriarListaVazia() {
        ContatoList lista = new ContatoList();
        assertNotNull(lista.getContatos());
        assertTrue(lista.getContatos().isEmpty());
    }

    @Test
    public void construtorComLista_devePreencherLista() {
        Contato c = new Contato("Ana", "ana@teste.com");
        List<Contato> contatos = Arrays.asList(c);

        ContatoList lista = new ContatoList(contatos);

        assertEquals(1, lista.getContatos().size());
        assertEquals("Ana", lista.getContatos().get(0).getNome());
    }

    @Test
    public void construtorComMultiplosContatos_deveManterOrdem() {
        Contato c1 = new Contato("Alpha", "alpha@teste.com");
        Contato c2 = new Contato("Beta", "beta@teste.com");
        Contato c3 = new Contato("Gama", "gama@teste.com");

        ContatoList lista = new ContatoList(Arrays.asList(c1, c2, c3));

        assertEquals(3, lista.getContatos().size());
        assertEquals("Alpha", lista.getContatos().get(0).getNome());
        assertEquals("Beta", lista.getContatos().get(1).getNome());
        assertEquals("Gama", lista.getContatos().get(2).getNome());
    }

    @Test
    public void setContatos_deveSubstituirLista() {
        ContatoList lista = new ContatoList();
        Contato c = new Contato("Bob", "bob@teste.com");
        lista.setContatos(Arrays.asList(c));

        assertEquals(1, lista.getContatos().size());
        assertEquals("Bob", lista.getContatos().get(0).getNome());
    }

    @Test
    public void setContatos_comListaVazia_deveEsvaziar() {
        ContatoList lista = new ContatoList(Arrays.asList(new Contato("X", "x@x.com")));
        lista.setContatos(Arrays.<Contato>asList());
        assertTrue(lista.getContatos().isEmpty());
    }
}

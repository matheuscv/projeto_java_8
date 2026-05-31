package br.com.crud.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

/**
 * Wrapper para serialização de lista de contatos via JAXB.
 * javax.xml.bind.* removido no Java 11 (disponível no JDK 1.8 sem dependência extra).
 */
@XmlRootElement(name = "contatos")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContatoList {

    @XmlElement(name = "contato")
    private List<Contato> contatos = new ArrayList<Contato>();

    public ContatoList() {}

    public ContatoList(List<Contato> contatos) {
        this.contatos = contatos;
    }

    public List<Contato> getContatos() { return contatos; }
    public void setContatos(List<Contato> contatos) { this.contatos = contatos; }
}

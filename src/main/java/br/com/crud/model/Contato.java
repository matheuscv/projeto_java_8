package br.com.crud.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlTransient;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Modelo de contato com APIs legadas do Java 1.8:
 * - java.util.Date      -> deprecated, substituída por java.time.LocalDateTime no Java 8+
 * - java.util.Calendar  -> deprecated, substituída por java.time no Java 8+
 * - finalize()          -> deprecated for removal desde Java 9; no Java 21 ainda existe mas será removido
 * - JAXB annotations    -> javax.xml.bind removido no Java 11
 */
@XmlRootElement(name = "contato")
@XmlAccessorType(XmlAccessType.FIELD)
public class Contato {

    @XmlElement
    private int id;

    @XmlElement
    private String nome;

    @XmlElement
    private String email;

    // java.util.Date - API de data legada, deprecated
    @XmlElement
    @XmlSchemaType(name = "dateTime")
    private Date dataCriacao;

    // java.util.Calendar - API de calendário legada, deprecated
    // XmlTransient porque Calendar não é serializável diretamente por JAXB
    @XmlTransient
    private Calendar dataAtualizacao;

    // Construtor sem args obrigatório para JAXB
    public Contato() {
        this.dataCriacao = new Date();
        this.dataAtualizacao = new GregorianCalendar(); // GregorianCalendar - API legada
    }

    public Contato(String nome, String email) {
        this.nome = nome;
        this.email = email;
        this.dataCriacao = new Date();                  // java.util.Date - API legada
        this.dataAtualizacao = new GregorianCalendar(); // java.util.Calendar - API legada
    }

    public void atualizarDataModificacao() {
        this.dataAtualizacao = Calendar.getInstance();  // Calendar.getInstance() - API legada
        int ano = dataAtualizacao.get(Calendar.YEAR);
        int mes = dataAtualizacao.get(Calendar.MONTH) + 1;
        int dia = dataAtualizacao.get(Calendar.DAY_OF_MONTH);
        int hora = dataAtualizacao.get(Calendar.HOUR_OF_DAY);
        int min = dataAtualizacao.get(Calendar.MINUTE);
        System.out.printf("[Contato] Modificado em: %02d/%02d/%d %02d:%02d%n", dia, mes, ano, hora, min);
    }

    /**
     * finalize() - deprecated for removal desde Java 9 (JEP 421 no Java 18 reforçou a deprecação).
     * No Java 21 ainda existe mas é considerado legado. Será removido em versão futura.
     * Substituto moderno: java.lang.ref.Cleaner (disponível desde Java 9).
     */
    @Override
    @SuppressWarnings("deprecation")
    protected void finalize() throws Throwable {
        System.out.println("[GC] finalize() chamado para: " + nome + " <" + email + ">");
        super.finalize();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Date getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(Date dataCriacao) { this.dataCriacao = dataCriacao; }
    public Calendar getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(Calendar dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }

    @Override
    public String toString() {
        return String.format("Contato{id=%d, nome='%s', email='%s'}", id, nome, email);
    }
}

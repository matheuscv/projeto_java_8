package br.com.crud.export;

import br.com.crud.model.Contato;
import br.com.crud.model.ContatoList;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.File;
import java.util.List;

/**
 * Exportação e importação de contatos em XML via JAXB.
 *
 * JAXB (javax.xml.bind.*) foi REMOVIDO no Java 11 (JEP 320 - Remove Java EE and CORBA Modules).
 * No Java 8, JAXB faz parte do JDK sem nenhuma dependência extra.
 *
 * Para usar no Java 11+: adicionar dependência jakarta.xml.bind-api + implementação
 * e migrar os pacotes de javax.xml.bind.* para jakarta.xml.bind.*
 */
public class XmlExporter {

    public void exportar(List<Contato> contatos, String nomeArquivo) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(ContatoList.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        ContatoList lista = new ContatoList(contatos);
        marshaller.marshal(lista, new File(nomeArquivo));

        System.out.printf("[JAXB] Exportados %d contato(s) para: %s%n", contatos.size(), nomeArquivo);
    }

    public List<Contato> importar(String nomeArquivo) throws JAXBException {
        File arquivo = new File(nomeArquivo);
        if (!arquivo.exists()) {
            throw new IllegalArgumentException("Arquivo não encontrado: " + nomeArquivo);
        }

        JAXBContext context = JAXBContext.newInstance(ContatoList.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        ContatoList lista = (ContatoList) unmarshaller.unmarshal(arquivo);

        int total = lista.getContatos() != null ? lista.getContatos().size() : 0;
        System.out.printf("[JAXB] Importados %d contato(s) de: %s%n", total, nomeArquivo);
        return lista.getContatos();
    }
}

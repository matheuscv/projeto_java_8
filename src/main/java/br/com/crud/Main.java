package br.com.crud;

import br.com.crud.dao.ContatoDAO;
import br.com.crud.export.XmlExporter;
import br.com.crud.service.ContatoService;
import br.com.crud.ui.ConsoleMenu;
import br.com.crud.validation.NashornValidator;

/**
 * Ponto de entrada da aplicação ContactCRUD — Java 21.
 */
public class Main {

    public static void main(String[] args) {
        NashornValidator validator = new NashornValidator();
        ContatoDAO dao             = new ContatoDAO();
        ContatoService service     = new ContatoService(dao, validator);
        XmlExporter exporter       = new XmlExporter();
        ConsoleMenu menu           = new ConsoleMenu(service, exporter);

        try {
            menu.iniciar();
        } finally {
            dao.fechar();
        }
    }
}

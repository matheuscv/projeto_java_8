package br.com.crud;

import br.com.crud.dao.ContatoDAO;
import br.com.crud.export.XmlExporter;
import br.com.crud.service.ContatoService;
import br.com.crud.ui.ConsoleMenu;
import br.com.crud.validation.NashornValidator;

import java.security.Permission;

/**
 * Ponto de entrada da aplicação.
 *
 * Demonstra SecurityManager - classe deprecated no Java 17 (JEP 411).
 * System.setSecurityManager(non-null) lança UnsupportedOperationException no Java 17+
 * (a menos que a propriedade do sistema seja habilitada).
 * No Java 24: classe completamente removida (JEP 486).
 */
public class Main {

    public static void main(String[] args) {
        instalarSecurityManager();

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

    /**
     * Instala um SecurityManager customizado - API legada do Java 1.8.
     *
     * Linha do tempo:
     *   Java 1.0  - SecurityManager introduzido
     *   Java 17   - deprecated for removal (JEP 411)
     *   Java 17+  - setSecurityManager(non-null) lança UnsupportedOperationException por padrão
     *   Java 24   - classe completamente removida (JEP 486)
     *
     * Substituto moderno: sem equivalente direto; usar controle de acesso na camada de aplicação.
     */
    @SuppressWarnings("deprecation")
    private static void instalarSecurityManager() {
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Permite tudo por padrão.
                    // Necessário para que SQLite JDBC e Nashorn funcionem sem restrições.
                }

                @Override
                public void checkWrite(String file) {
                    // Registra tentativas de escrita em arquivos não esperados
                    if (!file.endsWith(".db")
                            && !file.endsWith(".xml")
                            && !file.endsWith(".lck")
                            && !file.contains("sqlite")
                            && !file.contains("tmp")) {
                        System.out.println(
                            "[SecurityManager] Escrita verificada em arquivo inesperado: " + file);
                    }
                }

                @Override
                public void checkRead(String file) {
                    // Permite leitura de qualquer arquivo sem restrição
                }

                @Override
                public void checkExit(int status) {
                    System.out.println("[SecurityManager] Saída do sistema com código: " + status);
                    super.checkExit(status);
                }
            });
            System.out.println("[SecurityManager] Instalado com sucesso (Java 1.8).");

        } catch (UnsupportedOperationException e) {
            // Lançado no Java 17+ quando System.setSecurityManager é chamado com argumento não-nulo
            System.out.println("[SecurityManager] Não suportado nesta JVM (Java 17+): "
                    + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("[SecurityManager] Já instalado: " + e.getMessage());
        }
    }
}

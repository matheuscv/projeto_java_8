package br.com.crud.ui;

import br.com.crud.export.XmlExporter;
import br.com.crud.model.Contato;
import br.com.crud.service.ContatoService;

import javax.xml.bind.JAXBException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Observable;
import java.util.Observer;
import java.util.Scanner;

/**
 * Menu console que implementa Observer (padrão legado).
 *
 * java.util.Observer foi DEPRECATED no Java 9.
 * Também demonstra Thread.stop() que lança UnsupportedOperationException no Java 20+.
 */
@SuppressWarnings({"deprecation", "CallToThreadStopSuspendOrResumeManager"})
public class ConsoleMenu implements Observer {

    private static final String SEPARADOR = new String(new char[55]).replace('\0', '=');
    private static final String LINHA     = new String(new char[55]).replace('\0', '-');

    // java.text.SimpleDateFormat com java.util.Date - API legada
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    private final ContatoService service;
    private final XmlExporter exporter;
    private final Scanner scanner;

    private Thread autoSaveThread;
    private volatile boolean rodando = true;

    public ConsoleMenu(ContatoService service, XmlExporter exporter) {
        this.service  = service;
        this.exporter = exporter;
        this.scanner  = new Scanner(System.in, "UTF-8");

        // Observer.addObserver() - API deprecated desde Java 9
        service.addObserver(this);
    }

    /**
     * Observer.update() chamado pelo Observable após cada operação (deprecated desde Java 9).
     */
    @Override
    public void update(Observable fonte, Object evento) {
        System.out.println("\n  [Observer] Notificação recebida: " + evento);
    }

    public void iniciar() {
        iniciarAutoSave();
        exibirBoasVindas();

        int opcao = -1;
        while (opcao != 0) {
            exibirMenu();
            opcao = lerInteiro("  Opção: ");
            processarOpcao(opcao);
        }

        encerrar();
    }

    private void iniciarAutoSave() {
        autoSaveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (rodando) {
                    try {
                        Thread.sleep(30000); // verifica a cada 30s
                        if (rodando) {
                            System.out.println("\n  [AutoSave] Verificação periódica OK.");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });
        autoSaveThread.setDaemon(true);
        autoSaveThread.setName("thread-auto-save");
        autoSaveThread.start();
        System.out.println("[AutoSave] Thread iniciada: " + autoSaveThread.getName());
    }

    private void processarOpcao(int opcao) {
        switch (opcao) {
            case 1: listar();         break;
            case 2: incluir();        break;
            case 3: alterar();        break;
            case 4: excluir();        break;
            case 5: buscarPorNome();  break;
            case 6: exportarXml();    break;
            case 7: importarXml();    break;
            case 0:                   break;
            default:
                System.out.println("  Opção inválida. Tente novamente.");
        }
    }

    private void listar() {
        try {
            List<Contato> lista = service.listarTodos();
            System.out.println("\n" + SEPARADOR);
            if (lista.isEmpty()) {
                System.out.println("  Nenhum contato cadastrado.");
            } else {
                System.out.printf("  %-4s %-25s %-30s%n", "ID", "Nome", "E-mail");
                System.out.println("  " + LINHA);
                for (Contato c : lista) {
                    String data = c.getDataCriacao() != null ? SDF.format(c.getDataCriacao()) : "-";
                    System.out.printf("  %-4d %-25s %-30s%n",
                            c.getId(), c.getNome(), c.getEmail());
                    System.out.printf("       Criado em: %s%n", data);
                }
            }
            System.out.println(SEPARADOR);
        } catch (SQLException e) {
            System.err.println("  Erro ao listar: " + e.getMessage());
        }
    }

    private void incluir() {
        System.out.println("\n--- Incluir Contato ---");
        String nome  = lerString("  Nome : ");
        String email = lerString("  Email: ");
        try {
            Contato c = service.incluir(nome, email);
            System.out.println("  Contato incluído com ID: " + c.getId());
        } catch (IllegalArgumentException e) {
            System.err.println("  Validação: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("  Erro no banco: " + e.getMessage());
        }
    }

    private void alterar() {
        System.out.println("\n--- Alterar Contato ---");
        int id = lerInteiro("  ID do contato: ");
        try {
            Contato atual = service.buscarPorId(id);
            if (atual == null) {
                System.out.println("  Contato ID " + id + " não encontrado.");
                return;
            }
            System.out.println("  Atual: " + atual.getNome() + " / " + atual.getEmail());
            System.out.println("  (Enter para manter o valor atual)");
            String novoNome  = lerString("  Novo nome  [" + atual.getNome()  + "]: ");
            String novoEmail = lerString("  Novo email [" + atual.getEmail() + "]: ");
            if (novoNome.trim().isEmpty())  novoNome  = atual.getNome();
            if (novoEmail.trim().isEmpty()) novoEmail = atual.getEmail();

            boolean ok = service.alterar(id, novoNome, novoEmail);
            System.out.println(ok ? "  Contato alterado com sucesso." : "  Falha ao alterar.");
        } catch (IllegalArgumentException e) {
            System.err.println("  Validação: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("  Erro no banco: " + e.getMessage());
        }
    }

    private void excluir() {
        System.out.println("\n--- Excluir Contato ---");
        int id = lerInteiro("  ID do contato: ");
        System.out.print("  Confirma exclusão? (s/N): ");
        String confirmacao = scanner.nextLine().trim();
        if (!"s".equalsIgnoreCase(confirmacao)) {
            System.out.println("  Exclusão cancelada.");
            return;
        }
        try {
            boolean ok = service.excluir(id);
            System.out.println(ok
                    ? "  Contato excluído."
                    : "  Contato ID " + id + " não encontrado.");
        } catch (SQLException e) {
            System.err.println("  Erro no banco: " + e.getMessage());
        }
    }

    private void buscarPorNome() {
        System.out.println("\n--- Buscar por Nome ---");
        String termo = lerString("  Nome (parcial): ");
        try {
            List<Contato> lista = service.buscarPorNome(termo);
            if (lista.isEmpty()) {
                System.out.println("  Nenhum contato encontrado para: \"" + termo + "\"");
            } else {
                System.out.println("  Resultados encontrados: " + lista.size());
                for (Contato c : lista) {
                    System.out.printf("    [%d] %s <%s>%n", c.getId(), c.getNome(), c.getEmail());
                }
            }
        } catch (SQLException e) {
            System.err.println("  Erro: " + e.getMessage());
        }
    }

    private void exportarXml() {
        System.out.println("\n--- Exportar XML (JAXB) ---");
        String arquivo = lerString("  Nome do arquivo [contatos.xml]: ");
        if (arquivo.trim().isEmpty()) arquivo = "contatos.xml";
        try {
            List<Contato> lista = service.listarTodos();
            if (lista.isEmpty()) {
                System.out.println("  Nenhum contato para exportar.");
                return;
            }
            exporter.exportar(lista, arquivo);
            System.out.println("  Exportação concluída: " + arquivo);
        } catch (SQLException e) {
            System.err.println("  Erro ao buscar contatos: " + e.getMessage());
        } catch (JAXBException e) {
            System.err.println("  Erro JAXB: " + e.getMessage());
        }
    }

    private void importarXml() {
        System.out.println("\n--- Importar XML (JAXB) ---");
        String arquivo = lerString("  Nome do arquivo [contatos.xml]: ");
        if (arquivo.trim().isEmpty()) arquivo = "contatos.xml";
        try {
            List<Contato> importados = exporter.importar(arquivo);
            int inseridos = 0;
            for (Contato c : importados) {
                try {
                    service.incluir(c.getNome(), c.getEmail());
                    inseridos++;
                } catch (IllegalArgumentException e) {
                    System.out.printf("  Pulado (%s): %s%n", c.getEmail(), e.getMessage());
                } catch (SQLException e) {
                    System.out.printf("  Erro ao inserir %s: %s%n", c.getEmail(), e.getMessage());
                }
            }
            System.out.println("  Importação concluída: " + inseridos + " contato(s) inseridos.");
        } catch (IllegalArgumentException e) {
            System.err.println("  " + e.getMessage());
        } catch (JAXBException e) {
            System.err.println("  Erro JAXB: " + e.getMessage());
        }
    }

    private void encerrar() {
        rodando = false;

        if (autoSaveThread != null && autoSaveThread.isAlive()) {
            System.out.println("[AutoSave] Encerrando via Thread.stop()...");
            // Thread.stop() - deprecated desde Java 1.2
            // No Java 20+: lança UnsupportedOperationException
            // Ponto de falha real durante a migração para Java 21
            try {
                autoSaveThread.stop();
            } catch (UnsupportedOperationException e) {
                // Este bloco é alcançado no Java 20+
                System.out.println("[AutoSave] Thread.stop() não suportado nesta JVM: " + e.getMessage());
                autoSaveThread.interrupt(); // alternativa correta para Java moderno
            }
        }

        scanner.close();
        System.out.println("\n  Até logo!");
    }

    private void exibirMenu() {
        System.out.println("\n" + SEPARADOR);
        System.out.println("  ContactCRUD - Java 1.8");
        System.out.println(SEPARADOR);
        System.out.println("  1. Listar contatos");
        System.out.println("  2. Incluir contato");
        System.out.println("  3. Alterar contato");
        System.out.println("  4. Excluir contato");
        System.out.println("  5. Buscar por nome");
        System.out.println("  6. Exportar XML  (JAXB)");
        System.out.println("  7. Importar XML  (JAXB)");
        System.out.println("  0. Sair");
        System.out.println(SEPARADOR);
    }

    private void exibirBoasVindas() {
        System.out.println("\n" + SEPARADOR);
        System.out.println("  ContactCRUD - Demo de APIs Legadas Java 1.8");
        System.out.println(LINHA);
        System.out.println("  APIs em uso (removidas/quebradas no Java 21):");
        System.out.println("  * Nashorn ScriptEngine  -> removido no Java 15");
        System.out.println("  * JAXB (javax.xml.bind) -> removido no Java 11");
        System.out.println("  * SecurityManager       -> quebrado no Java 17+");
        System.out.println("  * Thread.stop()         -> quebrado no Java 20+");
        System.out.println("  * Observable/Observer   -> deprecated no Java 9");
        System.out.println("  * finalize()            -> deprecated no Java 9");
        System.out.println("  * java.util.Date/Cal.   -> deprecated no Java 8");
        System.out.println(SEPARADOR);
    }

    private String lerString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int lerInteiro(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("  Valor inválido. Digite um número inteiro.");
            }
        }
    }
}

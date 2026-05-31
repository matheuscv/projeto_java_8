package br.com.crud.service;

import br.com.crud.dao.ContatoDAO;
import br.com.crud.model.Contato;
import br.com.crud.validation.NashornValidator;

import java.sql.SQLException;
import java.util.List;
import java.util.Observable;

/**
 * Serviço de negócio que estende Observable (padrão legado).
 *
 * java.util.Observable e java.util.Observer foram DEPRECATED no Java 9.
 * No Java 21 ainda existem mas são considerados legados.
 * Substituto moderno: java.util.function (Consumer, BiConsumer) ou
 *                     padrão Observer implementado manualmente com List<Consumer<T>>.
 */
@SuppressWarnings("deprecation")
public class ContatoService extends Observable {

    private final ContatoDAO dao;
    private final NashornValidator validator;

    public ContatoService(ContatoDAO dao, NashornValidator validator) {
        this.dao = dao;
        this.validator = validator;
    }

    public Contato incluir(String nome, String email) throws SQLException {
        String nomeSanitizado = validator.sanitizarEntrada(nome);
        String emailSanitizado = validator.sanitizarEntrada(email);
        validar(nomeSanitizado, emailSanitizado);

        Contato contato = new Contato(nomeSanitizado, emailSanitizado);
        dao.inserir(contato);

        // Observable.setChanged() + notifyObservers() - API deprecated desde Java 9
        setChanged();
        notifyObservers("INCLUIDO:" + contato.getId());
        return contato;
    }

    public boolean alterar(int id, String novoNome, String novoEmail) throws SQLException {
        String nomeSanitizado = validator.sanitizarEntrada(novoNome);
        String emailSanitizado = validator.sanitizarEntrada(novoEmail);
        validar(nomeSanitizado, emailSanitizado);

        Contato contato = dao.buscarPorId(id);
        if (contato == null) {
            return false;
        }
        contato.setNome(nomeSanitizado);
        contato.setEmail(emailSanitizado);
        contato.atualizarDataModificacao(); // usa java.util.Calendar internamente

        boolean ok = dao.atualizar(contato);
        if (ok) {
            setChanged();
            notifyObservers("ALTERADO:" + id);
        }
        return ok;
    }

    public boolean excluir(int id) throws SQLException {
        boolean ok = dao.excluir(id);
        if (ok) {
            setChanged();
            notifyObservers("EXCLUIDO:" + id);
        }
        return ok;
    }

    public List<Contato> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public List<Contato> buscarPorNome(String nome) throws SQLException {
        return dao.buscarPorNome(nome);
    }

    public Contato buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    private void validar(String nome, String email) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        if (!validator.validarNome(nome)) {
            throw new IllegalArgumentException(
                "Nome inválido (deve ter entre 2 e 100 caracteres): " + nome);
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("E-mail não pode ser vazio.");
        }
        if (!validator.validarEmail(email)) {
            throw new IllegalArgumentException("E-mail inválido: " + email);
        }
    }
}

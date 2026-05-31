package br.com.crud.dao;

import br.com.crud.model.Contato;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DAO SQLite para operações CRUD de contatos.
 * Também demonstra finalize() para fechamento de conexão (padrão legado).
 */
public class ContatoDAO {

    private static final String DB_URL = "jdbc:sqlite:contatos.db";

    private Connection connection;

    public ContatoDAO() {
        this(DB_URL);
    }

    ContatoDAO(String dbUrl) {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(dbUrl);
            criarTabela();
            System.out.println("[DAO] Banco conectado: " + dbUrl);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco: " + e.getMessage(), e);
        }
    }

    private void criarTabela() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS contatos ("
                   + "  id          INTEGER PRIMARY KEY AUTOINCREMENT,"
                   + "  nome        TEXT    NOT NULL,"
                   + "  email       TEXT    NOT NULL UNIQUE,"
                   + "  data_criacao INTEGER NOT NULL"
                   + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    public Contato inserir(Contato contato) throws SQLException {
        String sql = "INSERT INTO contatos (nome, email, data_criacao) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, contato.getNome());
            pstmt.setString(2, contato.getEmail());
            pstmt.setLong(3, contato.getDataCriacao() != null
                    ? contato.getDataCriacao().getTime()
                    : System.currentTimeMillis());
            pstmt.executeUpdate();
            // getGeneratedKeys() não é suportado pelo driver JDBC3 do SQLite; usa last_insert_rowid()
            try (Statement stmt = connection.createStatement();
                 ResultSet rowid = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rowid.next()) {
                    contato.setId(rowid.getInt(1));
                }
            }
        }
        return contato;
    }

    public boolean atualizar(Contato contato) throws SQLException {
        String sql = "UPDATE contatos SET nome = ?, email = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, contato.getNome());
            pstmt.setString(2, contato.getEmail());
            pstmt.setInt(3, contato.getId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM contatos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    public Contato buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM contatos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public List<Contato> listarTodos() throws SQLException {
        List<Contato> lista = new ArrayList<Contato>();
        String sql = "SELECT * FROM contatos ORDER BY nome COLLATE NOCASE";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Contato> buscarPorNome(String nome) throws SQLException {
        List<Contato> lista = new ArrayList<Contato>();
        String sql = "SELECT * FROM contatos WHERE nome LIKE ? ORDER BY nome COLLATE NOCASE";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + nome + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Contato mapear(ResultSet rs) throws SQLException {
        Contato c = new Contato();
        c.setId(rs.getInt("id"));
        c.setNome(rs.getString("nome"));
        c.setEmail(rs.getString("email"));
        c.setDataCriacao(new Date(rs.getLong("data_criacao"))); // java.util.Date - API legada
        return c;
    }

    public void fechar() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DAO] Conexão encerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[DAO] Erro ao fechar conexão: " + e.getMessage());
        }
    }

    /**
     * finalize() como fallback de fechamento de conexão (padrão legado, não confiável).
     * Substituído por try-with-resources ou java.lang.ref.Cleaner no Java moderno.
     */
    @Override
    @SuppressWarnings("deprecation")
    protected void finalize() throws Throwable {
        fechar();
        super.finalize();
    }
}

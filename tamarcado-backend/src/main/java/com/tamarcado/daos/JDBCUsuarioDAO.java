package com.tamarcado.daos;

import com.tamarcado.database.ConexaoBanco;
import com.tamarcado.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class JDBCUsuarioDAO implements UsuarioDAO {

    private final ConexaoBanco conexaoBanco;

    public JDBCUsuarioDAO(ConexaoBanco conexaoBanco) {
        this.conexaoBanco = conexaoBanco;
    }

    public Usuario buscarUsuarioPorId(Long usuarioId) throws SQLException {
        String sql = "SELECT id, nome, email, senha_hash, antecedencia_minutos, provedor_login, google_sub "
                   + "FROM tamarcado_usuarios WHERE id = ?";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT id, nome, email, senha_hash, antecedencia_minutos, provedor_login, google_sub "
                   + "FROM tamarcado_usuarios WHERE email = ?";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public Usuario buscarPorGoogleSub(String googleSub) throws SQLException {
        String sql = "SELECT id, nome, email, senha_hash, antecedencia_minutos, provedor_login, google_sub "
                + "FROM tamarcado_usuarios WHERE google_sub = ?";

        try (Connection conn = conexaoBanco.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, googleSub);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }

        return null;
    }

    public Usuario cadastrarUsuario(Usuario usuario) throws SQLException {
        String provedor = (usuario.getProvedorLogin() == null || usuario.getProvedorLogin().isBlank())
                ? "LOCAL"
                : usuario.getProvedorLogin().trim().toUpperCase();

        String sql = "INSERT INTO tamarcado_usuarios "
                   + "(nome, email, senha_hash, telefone_whatsapp, opt_in_whatsapp, antecedencia_minutos, provedor_login, google_sub) "
                   + "VALUES (?, ?, ?, NULL, FALSE, ?, ?, ?)";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenhaHash());
            stmt.setInt(4, usuario.getAntecedenciaMinutos() > 0 ? usuario.getAntecedenciaMinutos() : 30);
            stmt.setString(5, provedor);
            stmt.setString(6, usuario.getGoogleSub());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getLong(1));
                }
            }
        }
        usuario.setProvedorLogin(provedor);
        return usuario;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(
                rs.getLong("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getInt("antecedencia_minutos"),
                rs.getString("provedor_login"),
                rs.getString("google_sub")
        );
        usuario.setSenhaHash(rs.getString("senha_hash"));
        return usuario;
    }
}
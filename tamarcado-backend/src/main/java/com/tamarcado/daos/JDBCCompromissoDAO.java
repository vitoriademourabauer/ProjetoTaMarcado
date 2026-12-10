package com.tamarcado.daos;

import com.tamarcado.database.ConexaoBanco;
import com.tamarcado.model.Compromisso;
import com.tamarcado.model.StatusCompromisso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JDBCCompromissoDAO implements CompromissoDAO {

    private final ConexaoBanco conexaoBanco;

    public JDBCCompromissoDAO(ConexaoBanco conexaoBanco) {
        this.conexaoBanco = conexaoBanco;
    }

    public Compromisso inserir(Compromisso compromisso) throws SQLException {
        String sql = "INSERT INTO tamarcado_compromissos "
                   + "(usuario_id, categoria_id, titulo, descricao, data_hora_inicio, data_hora_fim, status, lembrete_antecedencia_minutos) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, compromisso.getUsuarioId());
            stmt.setLong(2, compromisso.getCategoriaId());
            stmt.setString(3, compromisso.getTitulo());
            stmt.setString(4, compromisso.getDescricao());
            stmt.setTimestamp(5, converterParaTimestamp(compromisso.getDataHoraInicio()));
            stmt.setTimestamp(6, converterParaTimestamp(compromisso.getDataHoraFim()));

            stmt.setString(7, obterStatus(compromisso).name());
            stmt.setInt(8, compromisso.getLembreteAntecedenciaMinutos());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    compromisso.setId(chaves.getLong(1));
                }
            }
        }
        return compromisso;
    }

    public List<Compromisso> listarPorUsuarioId(Long usuarioId) throws SQLException {
        String sql = "SELECT id, usuario_id, categoria_id, titulo, descricao, data_hora_inicio, data_hora_fim, status, lembrete_antecedencia_minutos "
                   + "FROM tamarcado_compromissos WHERE usuario_id = ? ORDER BY data_hora_inicio ASC";
        List<Compromisso> compromissos = new ArrayList<>();

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    compromissos.add(mapearCompromisso(rs));
                }
            }
        }
        return compromissos;
    }

    public Compromisso buscarPorId(Long id, Long usuarioId) throws SQLException {
        String sql = "SELECT id, usuario_id, categoria_id, titulo, descricao, data_hora_inicio, data_hora_fim, status, lembrete_antecedencia_minutos "
                   + "FROM tamarcado_compromissos WHERE id = ? AND usuario_id = ?";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.setLong(2, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCompromisso(rs);
                }
            }
        }
        return null;
    }

    public void atualizar(Compromisso compromisso, Long usuarioId) throws SQLException {
        String sql = "UPDATE tamarcado_compromissos "
                   + "SET categoria_id = ?, titulo = ?, descricao = ?, data_hora_inicio = ?, data_hora_fim = ?, status = ?, lembrete_antecedencia_minutos = ? "
                   + "WHERE id = ? AND usuario_id = ?";

        try (Connection conn = conexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, compromisso.getCategoriaId());
            stmt.setString(2, compromisso.getTitulo());
            stmt.setString(3, compromisso.getDescricao());
            stmt.setTimestamp(4, converterParaTimestamp(compromisso.getDataHoraInicio()));
            stmt.setTimestamp(5, converterParaTimestamp(compromisso.getDataHoraFim()));

            stmt.setString(6, obterStatus(compromisso).name());
            stmt.setInt(7, compromisso.getLembreteAntecedenciaMinutos());
            stmt.setLong(8, compromisso.getId());
            stmt.setLong(9, usuarioId);
            stmt.executeUpdate();
        }
    }

    private Compromisso mapearCompromisso(ResultSet rs) throws SQLException {
        Timestamp inicioTs = rs.getTimestamp("data_hora_inicio");
        Timestamp fimTs = rs.getTimestamp("data_hora_fim");

        Compromisso compromisso = new Compromisso(
                rs.getLong("id"),
                rs.getLong("usuario_id"),
                rs.getLong("categoria_id"),
                rs.getString("titulo"),
                rs.getString("descricao"),
                inicioTs != null ? inicioTs.toLocalDateTime() : null,
                fimTs != null ? fimTs.toLocalDateTime() : null
        );

        String statusStr = rs.getString("status");
        if (statusStr != null && !statusStr.isBlank()) {
            compromisso.setStatus(StatusCompromisso.valueOf(statusStr));
        }
        compromisso.setLembreteAntecedenciaMinutos(rs.getInt("lembrete_antecedencia_minutos"));
        return compromisso;
    }

    private Timestamp converterParaTimestamp(LocalDateTime dataHora) {
        if (dataHora == null) {
            return null;
        }
        return Timestamp.valueOf(dataHora);
    }

    private StatusCompromisso obterStatus(Compromisso compromisso) {
        if (compromisso.getStatus() == null) {
            return StatusCompromisso.AGENDADO;
        }
        return compromisso.getStatus();
    }

    public void excluir(Long id, Long usuarioId) throws SQLException {
        String sql = "DELETE FROM tamarcado_compromissos WHERE id = ? AND usuario_id = ?";

        try (Connection conn = conexaoBanco.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.setLong(2, usuarioId);
            stmt.executeUpdate();
        }
    }
}
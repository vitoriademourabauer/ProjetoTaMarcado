package com.tamarcado.daos;

import com.tamarcado.model.NotificacaoLembrete;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface NotificacaoLembreteDAO {

    int gerarLembretesVencidos(LocalDateTime agora) throws SQLException;

    List<NotificacaoLembrete> listarPorUsuarioId(Long usuarioId) throws SQLException;

    void marcarComoLida(Long id, Long usuarioId) throws SQLException;

    void remover(Long id, Long usuarioId) throws SQLException;
}

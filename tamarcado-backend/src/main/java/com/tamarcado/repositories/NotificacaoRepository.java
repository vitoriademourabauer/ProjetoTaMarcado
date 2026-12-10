package com.tamarcado.repositories;

import com.tamarcado.daos.NotificacaoLembreteDAO;
import com.tamarcado.model.NotificacaoLembrete;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class NotificacaoRepository {

    private final NotificacaoLembreteDAO notificacaoDAO;

    public NotificacaoRepository(NotificacaoLembreteDAO notificacaoDAO) {
        this.notificacaoDAO = notificacaoDAO;
    }

    public List<NotificacaoLembrete> listarPorUsuarioId(Long usuarioId) throws SQLException {
        return notificacaoDAO.listarPorUsuarioId(usuarioId);
    }

    public int gerarLembretesVencidos(LocalDateTime agora) throws SQLException {
        return notificacaoDAO.gerarLembretesVencidos(agora);
    }

    public void marcarComoLida(Long id, Long usuarioId) throws SQLException {
        notificacaoDAO.marcarComoLida(id, usuarioId);
    }

    public void remover(Long id, Long usuarioId) throws SQLException {
        notificacaoDAO.remover(id, usuarioId);
    }
}

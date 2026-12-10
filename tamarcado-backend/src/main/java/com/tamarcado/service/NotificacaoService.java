package com.tamarcado.service;

import com.tamarcado.repositories.NotificacaoRepository;
import com.tamarcado.model.NotificacaoLembrete;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public List<NotificacaoLembrete> listarDoUsuario(Long usuarioId) throws SQLException {
        return notificacaoRepository.listarPorUsuarioId(usuarioId);
    }

    public int gerarLembretesVencidos(LocalDateTime agora) throws SQLException {
        return notificacaoRepository.gerarLembretesVencidos(agora);
    }

    public void marcarComoLida(Long notificacaoId, Long usuarioId) throws SQLException {
        notificacaoRepository.marcarComoLida(notificacaoId, usuarioId);
    }

    public void remover(Long notificacaoId, Long usuarioId) throws SQLException {
        notificacaoRepository.remover(notificacaoId, usuarioId);
    }
}

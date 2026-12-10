package com.tamarcado.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LembreteScheduler {

    private static final Logger LOGGER = Logger.getLogger(LembreteScheduler.class.getName());
    private static final long INTERVALO_SEGUNDOS = 15;

    private final NotificacaoService notificacaoService;
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public LembreteScheduler(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    public void iniciar() {
        executor.scheduleWithFixedDelay(
                this::gerarLembretesVencidos,
                0,
                INTERVALO_SEGUNDOS,
                TimeUnit.SECONDS
        );
    }

    public void parar() {
        executor.shutdownNow();
    }

    private void gerarLembretesVencidos() {
        try {
            notificacaoService.gerarLembretesVencidos(LocalDateTime.now());
        } catch (SQLException erro) {
            LOGGER.log(Level.SEVERE, "Não foi possível gerar os lembretes pendentes.", erro);
        }
    }
}

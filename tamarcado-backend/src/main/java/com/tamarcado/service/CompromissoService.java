package com.tamarcado.service;

import com.tamarcado.errors.ApplicationException;
import com.tamarcado.model.Compromisso;
import com.tamarcado.repositories.CategoriaRepository;
import com.tamarcado.repositories.CompromissoRepository;
import com.tamarcado.repositories.UsuarioRepository;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class CompromissoService {

    private static final int ANTECEDENCIA_MAXIMA_MINUTOS = 10080;

    private final CompromissoRepository compromissoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public CompromissoService(
            CompromissoRepository compromissoRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.compromissoRepository = compromissoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Compromisso> listarDoUsuario(Long usuarioId) throws SQLException {
        return compromissoRepository.listarPorUsuarioId(usuarioId);
    }

    public Compromisso criar(Long usuarioId, Compromisso novo) throws SQLException {
        if (novo == null) {
            throw ApplicationException.badRequest("Dados do compromisso são obrigatórios.");
        }
        validarAntecedenciaLembrete(novo.getLembreteAntecedenciaMinutos());
        validarCategoria(novo.getCategoriaId());

        try {
            Compromisso.validar(novo.getTitulo(), novo.getDataHoraInicio(), novo.getDataHoraFim());
        } catch (IllegalArgumentException erro) {
            throw ApplicationException.badRequest(erro.getMessage());
        }

        validarTempoAntecedencia(novo.getDataHoraInicio(), novo.getLembreteAntecedenciaMinutos());
        if (usuarioRepository.buscarPorId(usuarioId) == null) {
            throw ApplicationException.unauthorized("Sessão inválida. Entre novamente.");
        }

        // O dono do compromisso vem da sessão validada, não do usuárioId enviado no pedido.
        novo.setUsuarioId(usuarioId);
        return compromissoRepository.salvar(novo);
    }

    public Compromisso atualizar(Long id, Long usuarioId, Compromisso dados) throws SQLException {
        Compromisso atual = buscarDoUsuario(id, usuarioId);
        if (dados == null) {
            throw ApplicationException.badRequest("Selecione uma categoria válida.");
        }

        validarCategoria(dados.getCategoriaId());
        validarAntecedenciaLembrete(dados.getLembreteAntecedenciaMinutos());
        try {
            atual.alterar(dados.getTitulo(), dados.getDataHoraInicio(), dados.getDataHoraFim());
        } catch (IllegalArgumentException erro) {
            throw ApplicationException.badRequest(erro.getMessage());
        } catch (IllegalStateException erro) {
            throw ApplicationException.conflict(erro.getMessage());
        }

        validarTempoAntecedencia(dados.getDataHoraInicio(), dados.getLembreteAntecedenciaMinutos());
        atual.setCategoriaId(dados.getCategoriaId());
        atual.setDescricao(dados.getDescricao());
        atual.setLembreteAntecedenciaMinutos(dados.getLembreteAntecedenciaMinutos());
        compromissoRepository.atualizar(atual, usuarioId);
        return atual;
    }

    public void cancelar(Long id, Long usuarioId) throws SQLException {
        Compromisso compromisso = buscarDoUsuario(id, usuarioId);
        try {
            compromisso.cancelar();
        } catch (IllegalStateException erro) {
            throw ApplicationException.conflict(erro.getMessage());
        }
        compromissoRepository.atualizar(compromisso, usuarioId);
    }

    public void concluir(Long id, Long usuarioId) throws SQLException {
        Compromisso compromisso = buscarDoUsuario(id, usuarioId);
        try {
            compromisso.concluir();
        } catch (IllegalStateException erro) {
            throw ApplicationException.conflict(erro.getMessage());
        }
        compromissoRepository.atualizar(compromisso, usuarioId);
    }

    public void excluir(Long id, Long usuarioId) throws SQLException {
        buscarDoUsuario(id, usuarioId);
        compromissoRepository.excluir(id, usuarioId);
    }

    private Compromisso buscarDoUsuario(Long compromissoId, Long usuarioId) throws SQLException {
        Compromisso compromisso = compromissoRepository.buscarPorId(compromissoId, usuarioId);
        if (compromisso == null) {
            throw ApplicationException.notFound("Compromisso não encontrado.");
        }
        return compromisso;
    }

    private void validarCategoria(Long categoriaId) throws SQLException {
        if (categoriaId == null || categoriaRepository.buscarPorId(categoriaId) == null) {
            throw ApplicationException.badRequest("Selecione uma categoria válida.");
        }
    }

    private void validarAntecedenciaLembrete(int antecedenciaMinutos) {
        if (antecedenciaMinutos < 0 || antecedenciaMinutos > ANTECEDENCIA_MAXIMA_MINUTOS) {
            throw ApplicationException.badRequest(
                    "A antecedência do lembrete deve estar entre 0 e 10080 minutos."
            );
        }
    }

    private void validarTempoAntecedencia(LocalDateTime inicio, int antecedenciaMinutos) {
        // O lembrete precisa continuar no futuro no momento em que o compromisso é salvo.
        if (antecedenciaMinutos > 0
                && !inicio.isAfter(LocalDateTime.now().plusMinutes(antecedenciaMinutos))) {
            throw ApplicationException.badRequest(
                    "O início precisa estar depois do horário do lembrete. "
                    + "Escolha uma antecedência menor ou um horário mais distante."
            );
        }
    }
}

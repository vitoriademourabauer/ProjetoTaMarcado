package com.tamarcado.daos;

import com.tamarcado.model.Compromisso;
import java.sql.SQLException;
import java.util.List;

public interface CompromissoDAO {

    Compromisso inserir(Compromisso compromisso) throws SQLException;

    List<Compromisso> listarPorUsuarioId(Long usuarioId) throws SQLException;

    Compromisso buscarPorId(Long id, Long usuarioId) throws SQLException;

    void atualizar(Compromisso compromisso, Long usuarioId) throws SQLException;

    void excluir(Long id, Long usuarioId) throws SQLException;
}

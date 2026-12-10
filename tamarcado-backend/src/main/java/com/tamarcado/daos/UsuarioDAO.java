package com.tamarcado.daos;

import com.tamarcado.model.Usuario;
import java.sql.SQLException;

public interface UsuarioDAO {

    Usuario buscarUsuarioPorId(Long usuarioId) throws SQLException;

    Usuario buscarPorEmail(String email) throws SQLException;

    Usuario buscarPorGoogleSub(String googleSub) throws SQLException;

    Usuario cadastrarUsuario(Usuario usuario) throws SQLException;
}

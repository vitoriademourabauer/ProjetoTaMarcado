package com.tamarcado.daos;

import com.tamarcado.model.Categoria;
import java.sql.SQLException;
import java.util.List;

public interface CategoriaDAO {

    List<Categoria> listarTodas() throws SQLException;

    Categoria buscarPorId(Long id) throws SQLException;
}

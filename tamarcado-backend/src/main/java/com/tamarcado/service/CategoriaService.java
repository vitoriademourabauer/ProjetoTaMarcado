package com.tamarcado.service;

import com.tamarcado.model.Categoria;
import com.tamarcado.repositories.CategoriaRepository;
import java.sql.SQLException;
import java.util.List;

public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() throws SQLException {
        return categoriaRepository.listarTodas();
    }
}

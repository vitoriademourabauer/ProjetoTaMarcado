package com.tamarcado.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.tamarcado.errors.ApplicationException;
import com.tamarcado.model.Categoria;
import com.tamarcado.model.Compromisso;
import com.tamarcado.model.Usuario;
import com.tamarcado.daos.CategoriaDAO;
import com.tamarcado.daos.CompromissoDAO;
import com.tamarcado.daos.UsuarioDAO;
import com.tamarcado.repositories.CategoriaRepository;
import com.tamarcado.repositories.CompromissoRepository;
import com.tamarcado.repositories.UsuarioRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompromissoServiceTest {

    private final CompromissoRepositoryFake compromissoRepository = new CompromissoRepositoryFake();
    private final UsuarioRepositoryFake usuarioRepository = new UsuarioRepositoryFake();
    private final CategoriaRepositoryFake categoriaRepository = new CategoriaRepositoryFake();

    private CompromissoService compromissoService;

    @BeforeEach
    void setUp() {
        compromissoService = new CompromissoService(
                compromissoRepository,
                usuarioRepository,
                categoriaRepository
        );
    }

    @Test
    void criaCompromissoUsandoIdDoUsuarioAutenticado() throws Exception {
        Long usuarioAutenticadoId = 12L;
        usuarioRepository.usuarioExistente = new Usuario();
        categoriaRepository.categoriaExistente = new Categoria(3L, "Pessoal");

        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        Compromisso novo = new Compromisso(
                null,
                999L,
                3L,
                "Consulta",
                null,
                inicio,
                inicio.plusHours(1)
        );
        novo.setLembreteAntecedenciaMinutos(15);

        Compromisso salvo = compromissoService.criar(usuarioAutenticadoId, novo);

        assertEquals(usuarioAutenticadoId, salvo.getUsuarioId());
        assertEquals(novo, compromissoRepository.compromissoSalvo);
    }

    @Test
    void recusaAntecedenciaNegativaAntesDeAcessarOsRepositorios() {
        Compromisso novo = new Compromisso();
        novo.setLembreteAntecedenciaMinutos(-1);

        ApplicationException erro = assertThrows(
                ApplicationException.class,
                () -> compromissoService.criar(12L, novo)
        );

        assertEquals(ApplicationException.Tipo.BAD_REQUEST, erro.getTipo());
        assertEquals(0, compromissoRepository.quantidadeDeSalvamentos);
        assertEquals(0, usuarioRepository.quantidadeDeBuscas);
        assertEquals(0, categoriaRepository.quantidadeDeBuscas);
    }

    @Test
    void recusaLembreteQueSeriaDisparadoAntesDoHorarioDeCriacao() throws Exception {
        categoriaRepository.categoriaExistente = new Categoria(3L, "Pessoal");

        LocalDateTime inicio = LocalDateTime.now().plusMinutes(4);
        Compromisso novo = new Compromisso(
                null, null, 3L, "Consulta", null, inicio, inicio.plusHours(1)
        );
        novo.setLembreteAntecedenciaMinutos(5);

        ApplicationException erro = assertThrows(
                ApplicationException.class,
                () -> compromissoService.criar(12L, novo)
        );

        assertEquals(ApplicationException.Tipo.BAD_REQUEST, erro.getTipo());
        assertEquals(0, compromissoRepository.quantidadeDeSalvamentos);
        assertEquals(0, usuarioRepository.quantidadeDeBuscas);
    }

    @Test
    void naoPermiteAlterarCompromissoDeOutroUsuario() throws Exception {
        ApplicationException erro = assertThrows(
                ApplicationException.class,
                () -> compromissoService.atualizar(44L, 12L, new Compromisso())
        );

        assertEquals(ApplicationException.Tipo.NOT_FOUND, erro.getTipo());
        assertEquals(44L, compromissoRepository.ultimoIdPesquisado);
        assertEquals(12L, compromissoRepository.ultimoUsuarioPesquisado);
    }

    private static class CompromissoRepositoryFake extends CompromissoRepository {

        private Compromisso compromissoSalvo;
        private Long ultimoIdPesquisado;
        private Long ultimoUsuarioPesquisado;
        private int quantidadeDeSalvamentos;

        private CompromissoRepositoryFake() {
            super((CompromissoDAO) null);
        }

        @Override
        public Compromisso salvar(Compromisso compromisso) {
            quantidadeDeSalvamentos++;
            compromissoSalvo = compromisso;
            return compromisso;
        }

        @Override
        public Compromisso buscarPorId(Long id, Long usuarioId) {
            ultimoIdPesquisado = id;
            ultimoUsuarioPesquisado = usuarioId;
            return null;
        }
    }

    private static class UsuarioRepositoryFake extends UsuarioRepository {

        private Usuario usuarioExistente;
        private int quantidadeDeBuscas;

        private UsuarioRepositoryFake() {
            super((UsuarioDAO) null);
        }

        @Override
        public Usuario buscarPorId(Long usuarioId) {
            quantidadeDeBuscas++;
            return usuarioExistente;
        }
    }

    private static class CategoriaRepositoryFake extends CategoriaRepository {

        private Categoria categoriaExistente;
        private int quantidadeDeBuscas;

        private CategoriaRepositoryFake() {
            super((CategoriaDAO) null);
        }

        @Override
        public Categoria buscarPorId(Long id) {
            quantidadeDeBuscas++;
            return categoriaExistente;
        }
    }
}

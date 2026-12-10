package com.tamarcado.service;

import com.tamarcado.errors.ApplicationException;
import com.tamarcado.gateway.GoogleTokenGateway;
import com.tamarcado.gateway.IdentidadeGoogle;
import com.tamarcado.model.Usuario;
import com.tamarcado.repositories.UsuarioRepository;
import com.tamarcado.security.PasswordHasher;
import java.sql.SQLException;
import static com.tamarcado.errors.ApplicationException.Tipo.BAD_REQUEST;
import static com.tamarcado.errors.ApplicationException.Tipo.CONFLICT;
import static com.tamarcado.errors.ApplicationException.Tipo.NOT_FOUND;
import static com.tamarcado.errors.ApplicationException.Tipo.UNAUTHORIZED;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final GoogleTokenGateway googleTokenGateway;
    private final PasswordHasher passwordHasher;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            GoogleTokenGateway googleTokenGateway,
            PasswordHasher passwordHasher
    ) {
        this.usuarioRepository = usuarioRepository;
        this.googleTokenGateway = googleTokenGateway;
        this.passwordHasher = passwordHasher;
    }

    public Usuario cadastrar(Usuario novoUsuario) throws SQLException {
        if (novoUsuario == null) {
            throw new ApplicationException(BAD_REQUEST, "Dados do usuário são obrigatórios.");
        }

        String provedor = normalizarProvedor(novoUsuario.getProvedorLogin());
        novoUsuario.setProvedorLogin(provedor);

        if ("LOCAL".equals(provedor)) {
            return cadastrarUsuarioLocal(novoUsuario);
        }
        if ("GOOGLE".equals(provedor)) {
            return cadastrarUsuarioComGoogle(novoUsuario);
        }

        throw new ApplicationException(BAD_REQUEST, "Provedor inválido. Use LOCAL ou GOOGLE.");
    }

    private Usuario cadastrarUsuarioLocal(Usuario novoUsuario) throws SQLException {
        if (novoUsuario.getEmail() == null || novoUsuario.getEmail().isBlank()) {
            throw new ApplicationException(BAD_REQUEST, "E-mail é obrigatório.");
        }
        String emailNormalizado = novoUsuario.getEmail().trim().toLowerCase();

        Usuario usuarioExistente = usuarioRepository.buscarPorEmail(emailNormalizado);
        if (usuarioExistente != null) {
            throw new ApplicationException(CONFLICT, "E-mail já cadastrado.");
        }

        if (novoUsuario.getSenha() == null || novoUsuario.getSenha().isBlank()) {
            throw new ApplicationException(BAD_REQUEST, "Senha é obrigatória no cadastro normal.");
        }

        novoUsuario.setEmail(emailNormalizado);
        novoUsuario.setSenhaHash(passwordHasher.gerarHash(novoUsuario.getSenha()));
        novoUsuario.setSenha(null);
        novoUsuario.setGoogleSub(null);

        return usuarioRepository.cadastrar(novoUsuario);
    }

    private Usuario cadastrarUsuarioComGoogle(Usuario novoUsuario) throws SQLException {
        IdentidadeGoogle dadosGoogle = googleTokenGateway.verificar(novoUsuario.getGoogleSub());
        String emailGoogle = dadosGoogle.email();
        String identificadorGoogle = dadosGoogle.identificador();

        if (emailGoogle == null || emailGoogle.isBlank()
                || identificadorGoogle == null || identificadorGoogle.isBlank()) {
            throw new ApplicationException(UNAUTHORIZED, "Dados da conta Google incompletos.");
        }

        String emailInformado = novoUsuario.getEmail();
        String emailFinal = emailInformado == null || emailInformado.isBlank()
                ? emailGoogle.trim().toLowerCase()
                : emailInformado.trim().toLowerCase();

        if (!emailFinal.equalsIgnoreCase(emailGoogle.trim())) {
            throw new ApplicationException(
                    BAD_REQUEST,
                    "O e-mail informado deve corresponder à conta Google conectada."
            );
        }

        Usuario usuarioExistente = usuarioRepository.buscarPorEmail(emailFinal);
        if (usuarioExistente != null) {
            throw new ApplicationException(CONFLICT, "E-mail já cadastrado.");
        }

        if ((novoUsuario.getNome() == null || novoUsuario.getNome().isBlank())
                && dadosGoogle.nome() != null) {
            novoUsuario.setNome(dadosGoogle.nome());
        }

        novoUsuario.setEmail(emailFinal);
        novoUsuario.setGoogleSub(identificadorGoogle);
        novoUsuario.setSenha(null);
        novoUsuario.setSenhaHash(null);

        return usuarioRepository.cadastrar(novoUsuario);
    }

    private String normalizarProvedor(String provedorInformado) {
        if (provedorInformado == null || provedorInformado.isBlank()) {
            return "LOCAL";
        }
        return provedorInformado.trim().toUpperCase();
    }

    public Usuario cadastrarGoogle(
        String idToken,
        int antecedenciaMinutos
    ) throws SQLException {
        IdentidadeGoogle identidadeGoogle = googleTokenGateway.verificar(idToken);
        String emailGoogle = identidadeGoogle.email();
        String subGoogle = identidadeGoogle.identificador();

        if (emailGoogle == null || emailGoogle.isBlank()
                || subGoogle == null || subGoogle.isBlank()
                || !identidadeGoogle.emailVerificado()) {
            throw new ApplicationException(
                UNAUTHORIZED,
                "A conta Google não possui dados verificados."
            );
        }

        String email = emailGoogle.trim().toLowerCase();

        if (usuarioRepository.buscarPorEmail(email) != null) {
            throw new ApplicationException(
                CONFLICT,
                "Este e-mail já possui cadastro. Faça login com esse cadastro."
            );
        }

        Usuario novoUsuario = new Usuario();

        String nomeGoogle = identidadeGoogle.nome();
        novoUsuario.setNome(nomeGoogle == null ? email : nomeGoogle);
        novoUsuario.setEmail(email);
        novoUsuario.setAntecedenciaMinutos(antecedenciaMinutos);
        novoUsuario.setProvedorLogin("GOOGLE");
        novoUsuario.setGoogleSub(subGoogle);
        novoUsuario.setSenha(null);
        novoUsuario.setSenhaHash(null);

        return usuarioRepository.cadastrar(novoUsuario);
    }

    public Usuario autenticar(String email, String senha, String provedorInformado, String idTokenOuSub) throws SQLException {
        String provedor = normalizarProvedor(provedorInformado);
        if ("GOOGLE".equals(provedor)) {
            return autenticarComGoogle(idTokenOuSub);
        }
        if ("LOCAL".equals(provedor)) {
            return autenticarUsuarioLocal(email, senha);
        }

        throw new ApplicationException(BAD_REQUEST, "Provedor inválido. Use LOCAL ou GOOGLE.");
    }

    public Usuario buscarPorId(Long usuarioId) throws SQLException {
        return usuarioRepository.buscarPorId(usuarioId);
    }

    private Usuario autenticarComGoogle(String idToken) throws SQLException {
        IdentidadeGoogle dadosGoogle = googleTokenGateway.verificar(idToken);
        String identificadorGoogle = dadosGoogle.identificador();

        if (dadosGoogle.email() == null || dadosGoogle.email().isBlank()
                || identificadorGoogle == null || identificadorGoogle.isBlank()) {
            throw new ApplicationException(UNAUTHORIZED, "Dados da conta Google incompletos.");
        }

        Usuario usuario = usuarioRepository.buscarPorGoogleSub(identificadorGoogle);
        if (usuario == null) {
            throw new ApplicationException(
                    NOT_FOUND,
                    "Conta Google não cadastrada. Utilize a opção 'Se cadastrar'."
            );
        }

        if (!"GOOGLE".equalsIgnoreCase(usuario.getProvedorLogin())) {
            throw new ApplicationException(
                    UNAUTHORIZED,
                    "Este e-mail foi cadastrado com login normal (senha)."
            );
        }

        if (usuario.getGoogleSub() != null && !usuario.getGoogleSub().isBlank()
                && !identificadorGoogle.equals(usuario.getGoogleSub())) {
            throw new ApplicationException(UNAUTHORIZED, "Falha na autenticação com Google.");
        }

        return usuario;
    }

    private Usuario autenticarUsuarioLocal(String email, String senha) throws SQLException {
        if (email == null || email.isBlank()) {
            throw new ApplicationException(BAD_REQUEST, "E-mail é obrigatório.");
        }

        String emailNormalizado = email.trim().toLowerCase();
        Usuario usuario = usuarioRepository.buscarPorEmail(emailNormalizado);
        if (usuario == null) {
            throw new ApplicationException(
                    NOT_FOUND,
                    "Usuário não encontrado. Utilize a opção 'Se cadastrar'."
            );
        }

        boolean provedorLocal = "LOCAL".equalsIgnoreCase(usuario.getProvedorLogin());
        boolean senhaCorreta = passwordHasher.confere(senha, usuario.getSenhaHash());
        if (!provedorLocal || !senhaCorreta) {
            throw new ApplicationException(UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        return usuario;
    }

}
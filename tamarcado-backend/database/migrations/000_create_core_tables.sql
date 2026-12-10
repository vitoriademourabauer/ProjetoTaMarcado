-- Cria as tabelas usadas pelo cadastro, pela agenda e pelas categorias.
CREATE TABLE IF NOT EXISTS tamarcado_usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NULL,
    email VARCHAR(254) NOT NULL,
    senha_hash VARCHAR(255) NULL,
    telefone_whatsapp VARCHAR(32) NULL,
    opt_in_whatsapp BOOLEAN NOT NULL DEFAULT FALSE,
    antecedencia_minutos INT NOT NULL DEFAULT 30,
    provedor_login VARCHAR(20) NOT NULL DEFAULT 'LOCAL',
    google_sub VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tamarcado_usuarios_email (email),
    UNIQUE KEY uk_tamarcado_usuarios_google_sub (google_sub)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tamarcado_categorias (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tamarcado_categorias_nome (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tamarcado_compromissos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT NULL,
    data_hora_inicio DATETIME NOT NULL,
    data_hora_fim DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AGENDADO',
    lembrete_antecedencia_minutos INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_tamarcado_compromissos_usuario_inicio (usuario_id, data_hora_inicio),
    KEY idx_tamarcado_compromissos_categoria (categoria_id),
    CONSTRAINT fk_tamarcado_compromisso_usuario_cascade
        FOREIGN KEY (usuario_id)
        REFERENCES tamarcado_usuarios (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_tamarcado_compromissos_categoria
        FOREIGN KEY (categoria_id)
        REFERENCES tamarcado_categorias (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Estas categorias iniciais permitem criar compromissos logo após a instalação.
INSERT IGNORE INTO tamarcado_categorias (nome)
VALUES ('Estudos'), ('Pessoal'), ('Saúde'), ('Trabalho'), ('Outros');

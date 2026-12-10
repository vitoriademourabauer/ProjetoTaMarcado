import { useEffect, useState } from "react";
import { consultarFeriados } from "../services/api";

const FORM_VAZIO = {
  titulo: "",
  categoriaId: "",
  descricao: "",
  dataHoraInicio: "",
  dataHoraFim: "",
  lembreteAntecedenciaMinutos: 15,
};

const OPCOES_LEMBRETE = [
  { valor: 0, texto: "Sem lembrete" },
  { valor: 5, texto: "5 minutos antes" },
  { valor: 10, texto: "10 minutos antes" },
  { valor: 15, texto: "15 minutos antes" },
  { valor: 30, texto: "30 minutos antes" },
  { valor: 60, texto: "1 hora antes" },
];

function obterErroAntecedencia(dataHoraInicio, minutos) {
  if (!dataHoraInicio || minutos <= 0) return "";

  const inicioTimestamp = new Date(dataHoraInicio).getTime();
  if (
    Number.isFinite(inicioTimestamp) &&
    inicioTimestamp <= Date.now() + minutos * 60_000
  ) {
    return "Esse horário não permite a antecedência selecionada. Escolha um lembrete menor ou um início mais distante.";
  }
  return "";
}

function toDateTimeLocal(isoString) {
  if (!isoString) return "";
  return String(isoString).slice(0, 16);
}

function obterMinimoDataHora() {
  const data = new Date();
  data.setSeconds(0, 0);
  data.setMinutes(data.getMinutes() + 1);
  data.setMinutes(data.getMinutes() - data.getTimezoneOffset());

  return data.toISOString().slice(0, 16);
}

function validarFormulario(form) {
  if (!form.titulo.trim()) {
    return "Informe o título do compromisso.";
  }
  if (!form.categoriaId) {
    return "Selecione uma categoria.";
  }
  if (!form.dataHoraInicio || !form.dataHoraFim) {
    return "Informe data e hora de início e de fim.";
  }
  if (form.dataHoraInicio < obterMinimoDataHora()) {
    return "A data e o horário de início devem ser posteriores ao momento atual.";
  }

  const erroAntecedencia = obterErroAntecedencia(
    form.dataHoraInicio,
    Number(form.lembreteAntecedenciaMinutos)
  );
  if (erroAntecedencia) {
    return erroAntecedencia;
  }
  if (form.dataHoraFim <= form.dataHoraInicio) {
    return "A data/hora de fim deve ser posterior ao início.";
  }

  return "";
}

function criarFormularioInicial(compromisso) {
  if (!compromisso) return { ...FORM_VAZIO };

  return {
    titulo: compromisso.titulo || "",
    categoriaId: String(compromisso.categoriaId ?? ""),
    descricao: compromisso.descricao || "",
    dataHoraInicio: toDateTimeLocal(compromisso.dataHoraInicio),
    dataHoraFim: toDateTimeLocal(compromisso.dataHoraFim),
    lembreteAntecedenciaMinutos: String(compromisso.lembreteAntecedenciaMinutos ?? 0),
  };
}

export default function CompromissoForm({
  compromissoEmEdicao,
  onSalvar,
  onCancelarEdicao,
  salvando,
  categorias,
  carregandoCategorias,
}) {
  const [form, setForm] = useState(() => criarFormularioInicial(compromissoEmEdicao));
  const [feriadosCarregados, setFeriadosCarregados] = useState({
    data: "",
    nomes: [],
    erro: "",
  });
  const [erroLocal, setErroLocal] = useState("");
  const minimoDataHora = obterMinimoDataHora();
  const dataIso = form.dataHoraInicio ? form.dataHoraInicio.slice(0, 10) : "";
  const feriadosDaData = feriadosCarregados.data === dataIso
    ? feriadosCarregados.nomes
    : [];
  const erroFeriados = feriadosCarregados.data === dataIso
    ? feriadosCarregados.erro
    : "";

  useEffect(() => {
    if (!dataIso || dataIso.length !== 10) {
      return;
    }

    let ativo = true;
    consultarFeriados(dataIso)
      .then((lista) => {
        if (ativo) {
          setFeriadosCarregados({
            data: dataIso,
            nomes: Array.isArray(lista) ? lista : [],
            erro: "",
          });
        }
      })
      .catch(() => {
        if (ativo) {
          setFeriadosCarregados({
            data: dataIso,
            nomes: [],
            erro: "Não foi possível consultar os feriados. Tente novamente mais tarde.",
          });
        }
      });

    return () => {
      ativo = false;
    };
  }, [dataIso]);

  function handleChange(e) {
    const { name, value } = e.target;
    const formAtualizado = { ...form, [name]: value };
    setForm(formAtualizado);
    if (
      name === "dataHoraInicio" &&
      form.dataHoraInicio.slice(0, 10) !== value.slice(0, 10)
    ) {
      setFeriadosCarregados({ data: value.slice(0, 10), nomes: [], erro: "" });
    }
    setErroLocal(
      obterErroAntecedencia(
        formAtualizado.dataHoraInicio,
        Number(formAtualizado.lembreteAntecedenciaMinutos)
      )
    );
  }

  async function handleSubmit(e) {
    e.preventDefault();

    const erroValidacao = validarFormulario(form);
    if (erroValidacao) {
      setErroLocal(erroValidacao);
      return;
    }

    const payload = {
      categoriaId: Number(form.categoriaId),
      descricao: form.descricao.trim(),
      titulo: form.titulo.trim(),
      dataHoraInicio: form.dataHoraInicio,
      dataHoraFim: form.dataHoraFim,
      lembreteAntecedenciaMinutos: Number(form.lembreteAntecedenciaMinutos),
      status: compromissoEmEdicao?.status || "AGENDADO",
    };

    const ok = await onSalvar(payload, compromissoEmEdicao?.id);
    if (ok && !compromissoEmEdicao) {
      setForm({ ...FORM_VAZIO });
      setFeriadosCarregados({ data: "", nomes: [], erro: "" });
    }
  }

  return (
    <section className="panel commitment-form-panel">
      <div className="panel-heading">
        <div className="panel-title">
          <span className="panel-icon" aria-hidden="true">＋</span>
          <h2>{compromissoEmEdicao ? "Editar compromisso" : "Novo compromisso"}</h2>
        </div>
        {compromissoEmEdicao && (
          <button
            type="button"
            onClick={onCancelarEdicao}
            className="text-button"
          >
            Cancelar edição
          </button>
        )}
      </div>

      {erroLocal && (
        <div role="alert" className="form-message form-message--error">
          {erroLocal}
        </div>
      )}

      {feriadosDaData.length > 0 && (
        <div className="holiday-alert">
          <strong>Atenção — Feriado nacional nessa data:</strong>{" "}
          {feriadosDaData.join(", ")}
        </div>
      )}
      {erroFeriados && (
        <div role="status" className="holiday-alert">
          {erroFeriados}
        </div>
      )}

      <form onSubmit={handleSubmit} noValidate className="commitment-form">
        <div className="form-field">
          <label htmlFor="compromisso-titulo">
            Título do compromisso
          </label>
          <input
            id="compromisso-titulo"
            type="text"
            name="titulo"
            required
            value={form.titulo}
            onChange={handleChange}
            placeholder="Ex.: Reunião de alinhamento / Consulta"
          />
        </div>

        <div className="form-field">
          <label htmlFor="compromisso-descricao">
            Descrição (opcional)
          </label>
          <textarea
            id="compromisso-descricao"
            name="descricao"
            value={form.descricao}
            onChange={handleChange}
            rows={3}
            maxLength={2000}
            placeholder="Detalhes sobre o compromisso"
          />
        </div>

        <div className="form-field">
          <label htmlFor="compromisso-categoria">
            Categoria
          </label>
          <select
            id="compromisso-categoria"
            name="categoriaId"
            required
            value={form.categoriaId}
            onChange={handleChange}
            disabled={carregandoCategorias || categorias.length === 0}
          >
            <option value="">
              {carregandoCategorias
                ? "Carregando categorias..."
                : "Selecione uma categoria"}
            </option>
            {categorias.map((categoria) => (
              <option key={categoria.id} value={categoria.id}>
                {categoria.nome}
              </option>
            ))}
          </select>
        </div>

        <div className="form-field-row">
          <div className="form-field">
            <label htmlFor="compromisso-inicio">
              Início
            </label>
            <input
              id="compromisso-inicio"
              type="datetime-local"
              name="dataHoraInicio"
              required
              min={minimoDataHora}
              value={form.dataHoraInicio}
              onChange={handleChange}
            />
          </div>

          <div className="form-field">
            <label htmlFor="compromisso-fim">
              Fim
            </label>
            <input
              id="compromisso-fim"
              type="datetime-local"
              name="dataHoraFim"
              required
              min={form.dataHoraInicio || minimoDataHora}
              value={form.dataHoraFim}
              onChange={handleChange}
            />
          </div>
        </div>

        <div className="form-field">
          <label htmlFor="lembreteAntecedenciaMinutos">
            Avisar antes do compromisso
          </label>
          <select
            id="lembreteAntecedenciaMinutos"
            name="lembreteAntecedenciaMinutos"
            value={form.lembreteAntecedenciaMinutos}
            onChange={handleChange}
          >
            {OPCOES_LEMBRETE.map((opcao) => (
              <option
                key={opcao.valor}
                value={opcao.valor}
              >
                {opcao.texto}
              </option>
            ))}
          </select>
        </div>

        <button
          type="submit"
          disabled={salvando}
          className="button button--primary commitment-submit"
        >
          {salvando
            ? "Salvando..."
            : compromissoEmEdicao
            ? "Salvar alterações"
            : "Criar compromisso"}
        </button>
      </form>
    </section>
  );
}
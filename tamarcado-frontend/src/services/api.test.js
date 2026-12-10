import { afterEach, describe, expect, it, vi } from "vitest";
import { loginUsuario, obterSessao } from "./api.js";

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("cliente da API", () => {
  it("envia credenciais de sessão e devolve o usuário autenticado", async () => {
    const usuario = { id: 12, email: "teste@example.test" };
    const fetchMock = vi.fn().mockResolvedValue(
      new Response(JSON.stringify(usuario), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      }),
    );
    vi.stubGlobal("fetch", fetchMock);

    await expect(
      loginUsuario({ email: usuario.email, senha: "senha-teste", provedorLogin: "LOCAL" }),
    ).resolves.toEqual(usuario);

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/\/usuarios\/login$/),
      expect.objectContaining({
        method: "POST",
        credentials: "include",
        cache: "no-store",
      }),
    );
  });

  it("preserva o status e a mensagem de erros retornados pela API", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        new Response(JSON.stringify({ message: "Sessão ausente ou expirada." }), {
          status: 401,
          headers: { "Content-Type": "application/json" },
        }),
      ),
    );

    await expect(obterSessao()).rejects.toMatchObject({
      status: 401,
      message: "Sessão ausente ou expirada.",
    });
  });
});

import { useState } from "react";
import { api } from "../api.js";
import FormEdicao from "../componentes/FormEdicao.jsx";
import Carregando from "../componentes/Carregando.jsx";
import Vazio from "../componentes/Vazio.jsx";
import Logo from "../componentes/Logo.jsx";
import { linkMaps } from "../maps.js";

export default function Roteiro({ viagem, pontos, recarregar, aoExplorar }) {
  const [trechos, setTrechos] = useState([]);
  const [editando, setEditando] = useState(null); // id do ponto em edição
  // texto do carregando (null = nada carregando)
  const [aguardando, setAguardando] = useState(null);

  function calcular() {
    setAguardando("Calculando o caminho");
    return api.trechos(viagem.id).then(setTrechos).finally(() => setAguardando(null));
  }

  function otimizar() {
    setAguardando("Organizando a rota");
    setTrechos([]);
    api.otimizar(viagem.id).then(recarregar).finally(() => setAguardando(null));
  }

  // calcula os tempos antes de imprimir, para o PDF sair com eles
  function salvarPdf() {
    const pronto = trechos.length > 0 || pontos.length < 2 ? Promise.resolve() : calcular();
    pronto.finally(() => setTimeout(() => window.print(), 300));
  }

  // depois de mudar o roteiro os tempos ficam velhos
  const atualizar = () => { setTrechos([]); recarregar(); };

  function mover(indice, deslocamento) {
    const novaLista = [...pontos];
    const [ponto] = novaLista.splice(indice, 1);
    novaLista.splice(indice + deslocamento, 0, ponto);
    api.salvarOrdem(viagem.id, novaLista.map((p) => p.id)).then(atualizar);
  }

  function salvarEdicao(dados) {
    api.editarPonto(editando, dados).then(() => { setEditando(null); atualizar(); });
  }

  if (pontos.length === 0) {
    return (
      <Vazio desenho="mapa" titulo="Sua próxima aventura começa aqui">
        Escolha os lugares que quer conhecer em {viagem.cidade} e o bora lá! monta o caminho para você,
        com o tempo a pé e de carro entre eles.
        <br />
        <button className="botao vazio-botao" onClick={aoExplorar}>Explorar lugares</button>
      </Vazio>
    );
  }

  return (
    <section>
      <div className="roteiro-topo nao-imprimir">
        <h2>Meu roteiro</h2>
        <div className="acoes">
          <button className="botao" disabled={pontos.length < 2} onClick={calcular}>
            Calcular tempos
          </button>
          <button className="botao-leve" disabled={pontos.length < 3} onClick={otimizar}>
            Otimizar rota
          </button>
          <button className="botao-leve" onClick={salvarPdf}>Salvar em PDF</button>
        </div>
      </div>

      {/* só aparece no PDF */}
      <header className="so-impressao capa-pdf">
        <Logo claro />
        <h1>{viagem.nome}</h1>
        <p>📍 {viagem.cidade} · {pontos.length} paradas · gerado em {new Date().toLocaleDateString("pt-BR")}</p>
      </header>
      {aguardando && <Carregando texto={aguardando} />}

      {!aguardando && <ol className="trilha">
        {pontos.map((ponto, i) => (
          <li key={ponto.id}>
            <div className={ponto.visitado ? "parada visitada" : "parada"}>
              <span className="numero">{i + 1}</span>

              {editando === ponto.id ? (
                <FormEdicao ponto={ponto} aoSalvar={salvarEdicao} aoCancelar={() => setEditando(null)} />
              ) : (
                <>
                  <div className="parada-texto">
                    <label className="parada-nome">
                      <input type="checkbox" checked={ponto.visitado} onChange={() => api.alternarVisitado(ponto.id).then(recarregar)} />
                      {ponto.nome}
                    </label>
                    {ponto.anotacao && <p className="anotacao">{ponto.anotacao}</p>}
                    {ponto.endereco && <p className="endereco">{ponto.endereco}</p>}
                    <a className="link-mapa nao-imprimir" href={linkMaps(ponto)} target="_blank" rel="noreferrer">Ir pelo Google Maps</a>
                  </div>
                  <div className="controles nao-imprimir">
                    <button aria-label="Editar" onClick={() => setEditando(ponto.id)}>✎</button>
                    <button aria-label="Subir" disabled={i === 0} onClick={() => mover(i, -1)}>↑</button>
                    <button aria-label="Descer" disabled={i === pontos.length - 1} onClick={() => mover(i, 1)}>↓</button>
                    <button aria-label="Remover" onClick={() => api.remover(ponto.id).then(atualizar)}>✕</button>
                  </div>
                </>
              )}
            </div>

            {trechos[i] && (
              <div className="trecho">
                {trechos[i].opcoes.map((o) => (
                  <span key={o.meio}>
                    {o.meio}: {o.minutos >= 0 ? o.minutos + " min" : "sem rua perto"}
                  </span>
                ))}
              </div>
            )}
          </li>
        ))}
      </ol>}
      {trechos.length > 0 && (
        <p className="nota">
          Tempos estimados pelo OpenRouteService. "Sem rua perto": o ponto do lugar fica longe de qualquer rua
          (ex.: o centro de um parque nacional), então não dá para calcular o caminho até ele.
        </p>
      )}

      <p className="so-impressao rodape-pdf">Roteiro feito no bora lá! · {window.location.href}</p>
    </section>
  );
}

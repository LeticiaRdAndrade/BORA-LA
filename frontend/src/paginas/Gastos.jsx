import { useEffect, useState } from "react";
import { api } from "../api.js";
import Logo from "../componentes/Logo.jsx";

const real = (valor) => valor.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

export default function Gastos({ viagem }) {
  const [gastos, setGastos] = useState([]);
  const [descricao, setDescricao] = useState("");
  const [valor, setValor] = useState("");
  const [editando, setEditando] = useState(null); // id do gasto em edição

  const carregar = () => api.listarGastos(viagem.id).then(setGastos);
  useEffect(() => { carregar(); }, [viagem.id]);

  // o mesmo formulário cria e edita
  function salvar(e) {
    e.preventDefault();
    const dados = { descricao, valor: Number(valor) };
    const pedido = editando ? api.editarGasto(editando, dados) : api.adicionarGasto(viagem.id, dados);
    pedido.then(() => { limpar(); carregar(); });
  }

  function editar(gasto) {
    setEditando(gasto.id);
    setDescricao(gasto.descricao);
    setValor(String(gasto.valor));
  }

  function limpar() {
    setEditando(null);
    setDescricao("");
    setValor("");
  }

  const total = gastos.reduce((soma, g) => soma + g.valor, 0);

  return (
    <section>
      <div className="roteiro-topo nao-imprimir">
        <h2>Gastos da viagem</h2>
        <button className="botao-leve" disabled={gastos.length === 0} onClick={() => window.print()}>Salvar em PDF</button>
      </div>

      {/* só aparece no PDF (mesmo modelo do roteiro) */}
      <header className="so-impressao capa-pdf">
        <Logo claro />
        <h1>Gastos · {viagem.nome}</h1>
        <p>📍 {viagem.cidade} · {gastos.length} gastos · gerado em {new Date().toLocaleDateString("pt-BR")}</p>
      </header>

      <form className="busca nao-imprimir" onSubmit={salvar}>
        <input value={descricao} onChange={(e) => setDescricao(e.target.value)} placeholder="Ex.: Hotel" aria-label="Descrição" maxLength={100} required />
        <input className="campo-valor" type="number" step="0.01" min="0" value={valor} onChange={(e) => setValor(e.target.value)}
               placeholder="R$" aria-label="Valor" required />
        <button className="botao">{editando ? "Salvar" : "Adicionar"}</button>
        {editando && <button type="button" className="botao-leve" onClick={limpar}>Cancelar</button>}
      </form>

      {gastos.map((g) => (
        <div key={g.id} className="parada">
          <span className="gasto-nome">{g.descricao}</span>
          <strong>{real(g.valor)}</strong>
          <div className="controles nao-imprimir">
            <button aria-label="Editar" onClick={() => editar(g)}>✎</button>
            <button aria-label="Remover" onClick={() => api.removerGasto(g.id).then(carregar)}>✕</button>
          </div>
        </div>
      ))}
      <p className="total">Total: {real(total)}</p>
      <p className="so-impressao rodape-pdf">Gastos anotados no bora lá! · {window.location.href}</p>
    </section>
  );
}

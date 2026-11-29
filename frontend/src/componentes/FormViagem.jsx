import { useEffect, useState } from "react";
import { api } from "../api.js";

// usado para criar (tela inicial) e editar (cabeçalho) a viagem
export default function FormViagem({ viagem, textoBotao, aoSalvar, aoCancelar }) {
  const [nome, setNome] = useState(viagem?.nome || "");
  const [cidade, setCidade] = useState(viagem?.cidade || "");
  const [sugestoes, setSugestoes] = useState([]);
  const [noCampo, setNoCampo] = useState(false);
  const [erro, setErro] = useState("");

  // espera 300 ms sem digitar antes de buscar e ignora resposta atrasada de um texto antigo
  useEffect(() => {
    if (cidade.length < 3) return setSugestoes([]);
    let atual = true;
    const espera = setTimeout(() => api.cidades(cidade).then((l) => atual && setSugestoes(l)).catch(() => {}), 300);
    return () => { atual = false; clearTimeout(espera); };
  }, [cidade]);

  function enviar(e) {
    e.preventDefault();
    setErro("");
    aoSalvar(nome, cidade).catch(() => setErro("Não consegui salvar. Tente de novo."));
  }

  return (
    <form className="painel" onSubmit={enviar}>
      <label>
        Nome da viagem
        <input value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Férias de verão" required />
      </label>
      <label className="campo-cidade">
        Cidade
        <input value={cidade} onChange={(e) => setCidade(e.target.value)} onFocus={() => setNoCampo(true)}
               onBlur={() => setNoCampo(false)} placeholder="Ex.: Santos (escolha na lista)" autoComplete="off" required />
        {/* onMouseDown porque acontece antes do campo perder o foco */}
        {noCampo && sugestoes.length > 0 && !sugestoes.includes(cidade) && (
          <ul className="sugestoes">
            {sugestoes.map((s) => (
              <li key={s} onMouseDown={(e) => { e.preventDefault(); setCidade(s); }}>📍 {s}</li>
            ))}
          </ul>
        )}
      </label>
      <div className="acoes">
        <button className="botao">{textoBotao}</button>
        {aoCancelar && <button type="button" className="botao-leve" onClick={aoCancelar}>Cancelar</button>}
      </div>
      {erro && <p className="erro">{erro}</p>}
    </form>
  );
}

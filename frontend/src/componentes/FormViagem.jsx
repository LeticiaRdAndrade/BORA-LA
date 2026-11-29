import { useEffect, useState } from "react";
import { api } from "../api.js";

// Formulário da viagem (nome + cidade). Uso o mesmo na tela inicial (criar) e no cabeçalho (editar).
// Quando vem uma "viagem", os campos já começam preenchidos com os dados dela.
export default function FormViagem({ viagem, textoBotao, aoSalvar, aoCancelar }) {
  const [nome, setNome] = useState(viagem?.nome || "");
  const [cidade, setCidade] = useState(viagem?.cidade || "");
  const [sugestoes, setSugestoes] = useState([]);
  const [noCampo, setNoCampo] = useState(false); // a lista só aparece enquanto o cursor está no campo cidade
  const [erro, setErro] = useState("");

  // Sugestões de cidade (com estado e país), a partir de 3 letras. Espero a pessoa parar de digitar
  // por 300 ms antes de perguntar ao back-end (senão seria um pedido por letra), e ignoro a resposta
  // de um texto antigo que chegar atrasada ("atual" vira false quando o texto muda)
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
        {/* lista de sugestões embaixo do campo; some quando a cidade escolhida já é uma delas.
            Uso onMouseDown (e não onClick) porque ele acontece antes do campo perder o foco */}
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

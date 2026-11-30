import { useEffect, useState } from "react";
import { api } from "./api.js";
import { NOME } from "./config.js";
import Cabecalho from "./componentes/Cabecalho.jsx";
import Carregando from "./componentes/Carregando.jsx";
import Inicio from "./paginas/Inicio.jsx";
import Explorar from "./paginas/Explorar.jsx";
import Digitar from "./paginas/Digitar.jsx";
import Roteiro from "./paginas/Roteiro.jsx";
import Gastos from "./paginas/Gastos.jsx";

// sem login: o número da viagem fica no link (ex.: /#7)
const idDoLink = () => window.location.hash.slice(1);

export default function App() {
  const [viagem, setViagem] = useState(null);
  const [pontos, setPontos] = useState([]);
  const [aba, setAba] = useState("explorar");
  const [carregando, setCarregando] = useState(true);

  const carregarPontos = (id) => api.listarPontos(id).then(setPontos);

  function entrar(v) {
    window.location.hash = v.id;
    setViagem(v);
    carregarPontos(v.id);
  }

  useEffect(() => {
    const id = idDoLink();
    if (!id) return setCarregando(false);
    api.buscarViagem(id).then(entrar).catch(() => {}).finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    document.title = viagem ? `${viagem.nome} · ${NOME}` : NOME;
  }, [viagem]);

  if (carregando) return <Carregando texto="Abrindo sua viagem" telaCheia />;

  if (!viagem) {
    return <Inicio aoCriar={(nome, cidade) => api.criarViagem(nome, cidade).then(entrar)} />;
  }

  const recarregar = () => carregarPontos(viagem.id);

  const editarViagem = (nome, cidade) => api.editarViagem(viagem.id, nome, cidade).then(setViagem);

  // a viagem continua no banco e abre de novo pelo link
  function novaViagem() {
    window.location.hash = "";
    setViagem(null);
    setPontos([]);
    setAba("explorar");
  }

  return (
    <>
      <Cabecalho viagem={viagem} totalPontos={pontos.length} aba={aba} aoTrocarAba={setAba}
                 aoEditar={editarViagem} aoNovaViagem={novaViagem} />
      <main>
        {aba === "explorar" && <Explorar viagem={viagem} pontos={pontos} recarregar={recarregar} />}
        {aba === "digitar" && <Digitar viagem={viagem} pontos={pontos} recarregar={recarregar} />}
        {aba === "roteiro" && <Roteiro viagem={viagem} pontos={pontos} recarregar={recarregar} aoExplorar={() => setAba("explorar")} />}
        {aba === "gastos" && <Gastos viagem={viagem} />}
      </main>
    </>
  );
}

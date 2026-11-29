import Logo from "./Logo.jsx";

// telaCheia: só ao abrir o site
export default function Carregando({ texto, telaCheia = false }) {
  return (
    <div className={telaCheia ? "bl-loading tela-cheia" : "bl-loading"} role="status">
      <div className="giro">
        <svg className="giro-aviao" viewBox="0 0 24 20" aria-hidden="true">
          <path d="M1 8L23 1L13 19L10 11z" fill="var(--ceu)" />
          <path d="M10 11L23 1" stroke="var(--roxo)" strokeWidth="1.2" opacity="0.6" />
        </svg>
      </div>
      {telaCheia && <Logo />}
      <p className="bl-mensagem">
        {texto}<span className="bl-pontos"><span>.</span><span>.</span><span>.</span></span>
      </p>
    </div>
  );
}

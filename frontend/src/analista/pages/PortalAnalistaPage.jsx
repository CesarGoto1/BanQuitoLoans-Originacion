import SolicitudesPagina from './SolicitudesPagina.jsx'

export default function PortalAnalistaPage({ analista, onSalir }) {
  return (
    <>
      <header className="bq-cabecera">
        <div className="bq-marca">
          <img className="bq-logo" src="/logo-bq.png" alt="BanQuito" />
          <span className="bq-marca-nombre">BanQuito</span>
          <span className="bq-marca-app">Portal del analista</span>
        </div>
        <div className="bq-cabecera-usuario">
          <span>{analista.nombre}</span>
          <button type="button" className="bq-btn bq-btn-secundario bq-btn-sm" onClick={onSalir}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <main className="bq-portal-contenido">
        <SolicitudesPagina />
      </main>
    </>
  )
}

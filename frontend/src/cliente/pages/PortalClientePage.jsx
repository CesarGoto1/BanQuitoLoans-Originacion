import { useState } from 'react'
import SimulacionPage from './SimulacionPage.jsx'
import SolicitudPage from './SolicitudPage.jsx'
import MisSolicitudesPage from './MisSolicitudesPage.jsx'

const SECCIONES = [
  { id: 'simulacion', etiqueta: 'Simular crédito', pagina: SimulacionPage },
  { id: 'solicitud', etiqueta: 'Solicitar crédito', pagina: SolicitudPage },
  { id: 'solicitudes', etiqueta: 'Mis solicitudes', pagina: MisSolicitudesPage },
]

export default function PortalClientePage({ cliente, onSalir }) {
  const [seccionId, setSeccionId] = useState(SECCIONES[0].id)
  const [simulado, setSimulado] = useState(null)

  function abrir(id) {
    setSimulado(null)
    setSeccionId(id)
  }

  function solicitarSimulado(prestamo) {
    setSimulado(prestamo)
    setSeccionId('solicitud')
  }

  const Pagina = SECCIONES.find((seccion) => seccion.id === seccionId).pagina

  return (
    <>
      <header className="bq-cabecera">
        <div className="bq-marca">
          <img className="bq-logo" src="/logo-bq.png" alt="BanQuito" />
          <span className="bq-marca-nombre">BanQuito</span>
          <span className="bq-marca-app">Solicitud de crédito</span>
        </div>
        <div className="bq-cabecera-usuario">
          <span>{cliente.nombresCliente}</span>
          <button type="button" className="bq-btn bq-btn-secundario bq-btn-sm" onClick={onSalir}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <nav className="bq-menu">
        {SECCIONES.map((seccion) => (
          <button
            key={seccion.id}
            type="button"
            className="bq-menu-item"
            aria-current={seccion.id === seccionId ? 'page' : undefined}
            onClick={() => abrir(seccion.id)}
          >
            {seccion.etiqueta}
          </button>
        ))}
      </nav>
      <Pagina
        key={`${seccionId}-${simulado ? 'simulado' : 'vacio'}`}
        customer={cliente}
        simulatedLoan={simulado}
        onRequest={solicitarSimulado}
      />
    </>
  )
}

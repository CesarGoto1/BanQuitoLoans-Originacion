import { useState } from 'react'
import InicioSesionPage from './InicioSesionPage.jsx'
import PortalClientePage from './cliente/pages/PortalClientePage.jsx'
import PortalAnalistaPage from './analista/pages/PortalAnalistaPage.jsx'
import { clearCustomerSession, getCustomerSession, saveCustomerSession } from './cliente/services/sesionCliente.js'
import { clearAnalystSession, getAnalystSession, saveAnalystSession } from './analista/services/sesionAnalista.js'

export default function App() {
  const [cliente, setCliente] = useState(getCustomerSession)
  const [analista, setAnalista] = useState(getAnalystSession)

  function ingresar(sesion) {
    if (sesion.rol === 'ANALISTA') {
      saveAnalystSession(sesion)
      setAnalista(sesion)
      return
    }
    const datos = { cedulaCliente: sesion.cedula, nombresCliente: sesion.nombre, apellidosCliente: '' }
    saveCustomerSession(datos)
    setCliente(datos)
  }

  function salir() {
    clearCustomerSession()
    clearAnalystSession()
    setCliente(null)
    setAnalista(null)
  }

  if (analista) {
    document.title = 'BanQuito · Portal del analista'
    return <PortalAnalistaPage analista={analista} onSalir={salir} />
  }
  if (cliente) {
    document.title = 'BanQuito · Solicitud de crédito'
    return <PortalClientePage cliente={cliente} onSalir={salir} />
  }
  document.title = 'BanQuito · Originación'
  return <InicioSesionPage onLogin={ingresar} />
}

import { useState } from 'react'
import { iniciarSesion } from './accesoApi.js'

export default function InicioSesionPage({ onLogin }) {
  const [cedula, setCedula] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  async function enviar(event) {
    event.preventDefault()
    setError('')
    setCargando(true)
    try {
      onLogin(await iniciarSesion(cedula))
    } catch (e) {
      setError(e.message)
    } finally {
      setCargando(false)
    }
  }

  return (
    <main className="bq-ingreso">
      <section className="bq-ingreso-panel">
        <div className="bq-marca">
          <img className="bq-logo" src="/logo-bq.png" alt="BanQuito" />
          <span className="bq-marca-nombre">BanQuito</span>
        </div>
        <div className="bq-ingreso-mensaje">
          <span className="bq-ingreso-etiqueta">Originación de crédito</span>
          <h1>
            Tu crédito, <em>cuota a cuota.</em>
          </h1>
          <p className="bq-ingreso-descripcion">
            Simula, solicita y da seguimiento a tu crédito. Los analistas revisan y resuelven las solicitudes desde aquí.
          </p>
        </div>
      </section>
      <section className="bq-ingreso-formulario">
        <form onSubmit={enviar} noValidate>
          <h2>Ingresa a tu cuenta</h2>
          <div className={error ? 'bq-campo bq-error' : 'bq-campo'}>
            <label className="bq-label" htmlFor="cedula">
              Cédula
            </label>
            <input
              className="bq-input"
              id="cedula"
              inputMode="numeric"
              maxLength={10}
              value={cedula}
              onChange={(event) => setCedula(event.target.value.replace(/\D/g, ''))}
              aria-invalid={Boolean(error)}
            />
            {error ? (
              <span className="bq-ayuda" role="alert">
                {error}
              </span>
            ) : null}
          </div>
          <button type="submit" className="bq-btn bq-btn-primario" disabled={cedula.length !== 10 || cargando}>
            {cargando ? 'Ingresando...' : 'Ingresar'}
          </button>
        </form>
      </section>
    </main>
  )
}

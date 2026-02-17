import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getBarbers } from '../api/barbers'
import { getServices } from '../api/services'
import { cancelAppointmentAdmin, getPendingAppointments } from '../api/appointments'

export default function Admin() {
  const [barbers, setBarbers] = useState([])
  const [services, setServices] = useState([])
  const [appointments, setAppointments] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [msg, setMsg] = useState(null)

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    window.location.href = '/login'
  }

  useEffect(() => {
    let cancelled = false

    ;(async () => {
      try {
        const [bRes, sRes] = await Promise.all([getBarbers(), getServices()])
        if (cancelled) return
        setBarbers(bRes.data || [])
        setServices(sRes.data || [])
      } catch (e) {
        if (cancelled) return
        setMsg('No se pudo cargar catalogos.')
      }
    })()

    return () => {
      cancelled = true
    }
  }, [])

  const loadAppointments = async () => {
    setError(null)
    setLoading(true)
    try {
      const res = await getPendingAppointments()
      setAppointments(res.data || [])
    } catch (e) {
      console.error(e)
      setError('Error cargando citas pendientes.')
      setAppointments([])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAppointments()
  }, [])

  const cancelAppointment = async (id) => {
    setMsg(null)
    try {
      await cancelAppointmentAdmin(id)
      setMsg('Cita cancelada.')
      await loadAppointments()
    } catch (e) {
      console.error(e)
      setMsg('No se pudo cancelar la cita.')
    }
  }

  const barberNameById = (id) => barbers.find((b) => b.id === id)?.name || `Barbero ${id}`
  const serviceNameById = (id) => services.find((s) => s.id === id)?.name || `Servicio ${id}`
  const formatDateTime = (value) => {
    const date = new Date(value)
    return Number.isNaN(date.getTime())
      ? value
      : date.toLocaleString('es-ES', { dateStyle: 'medium', timeStyle: 'short' })
  }

  return (
    <div className="container">
      <div className="hero">
        <span className="heroBadge">Admin</span>
        <h1 className="heroTitle">Panel de control de citas</h1>
        <p className="heroSub">
          Gestiona las citas pendientes, revisa al cliente y toma decisiones rapido.
        </p>
      </div>

      <div className="pageHeader">
        <h2>Panel admin</h2>
        <div>
          <Link className="ghostBtn" to="/">
            Volver
          </Link>
          <button className="ghostBtn" type="button" onClick={logout}>
            Cerrar sesion
          </button>
        </div>
      </div>

      <div className="appointments">
        <h2>Citas pendientes</h2>

        {loading && <p>Cargando citas...</p>}
        {error && <p className="msg">{error}</p>}

        {!loading && !error && appointments.length === 0 && (
          <p>No hay citas pendientes.</p>
        )}

        {!loading && !error && appointments.length > 0 && (
          <div className="apptList">
            {appointments.map((appt) => (
              <div className="apptRow" key={appt.id}>
                <div>
                  <div className="apptTitle">
                    {barberNameById(appt.barberId)} - {serviceNameById(appt.serviceId)}
                  </div>
                  <div className="apptTime">{appt.userName || 'Nombre no disponible'}</div>
                  <div className="apptTime">{formatDateTime(appt.startAt)}</div>
                </div>
                <button
                  className="ghostBtn"
                  type="button"
                  onClick={() => cancelAppointment(appt.id)}
                >
                  Cancelar
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {msg && <p className="msg">{msg}</p>}
    </div>
  )
}

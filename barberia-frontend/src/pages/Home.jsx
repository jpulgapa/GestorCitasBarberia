import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getBarbers } from '../api/barbers'
import { getServices } from '../api/services'
import { getAvailability } from '../api/availability'
import { cancelMyAppointment, createAppointment, getMyAppointments } from '../api/appointments'

export default function Home() {
  const [barbers, setBarbers] = useState([])
  const [services, setServices] = useState([])

  const [barberId, setBarberId] = useState('')
  const [serviceId, setServiceId] = useState('')

  // Día que el usuario ve (yyyy-MM-dd)
  const [day, setDay] = useState('2026-02-16')

  // Step fijo (NO se muestra al cliente)
  const STEP_MINUTES = 5

  const [availability, setAvailability] = useState(null)
  const [msg, setMsg] = useState(null)
  const [loadingSlots, setLoadingSlots] = useState(false)
  const [myAppointments, setMyAppointments] = useState([])
  const [loadingMine, setLoadingMine] = useState(false)
  const [mineError, setMineError] = useState(null)

  const closeAvailability = () => {
    setAvailability(null)
  }

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    window.location.href = '/login'
  }

  const isAdmin = localStorage.getItem('role') === 'ADMIN'

  // Carga inicial: barberos + servicios
  useEffect(() => {
    let cancelled = false

    ;(async () => {
      const [bRes, sRes] = await Promise.all([getBarbers(), getServices()])
      if (cancelled) return

      setBarbers(bRes.data || [])
      setServices(sRes.data || [])

      if (bRes.data?.length) setBarberId(String(bRes.data[0].id))
      if (sRes.data?.length) setServiceId(String(sRes.data[0].id))
    })().catch((e) => {
      console.error(e)
      setMsg('Error cargando catálogos.')
    })

    return () => {
      cancelled = true
    }
  }, [])

  const dayToBackendLocalDateTime = (yyyyMMdd) => `${yyyyMMdd}T00:00:00`

  const loadAvailability = async () => {
    if (!barberId) return

    setMsg(null)
    setLoadingSlots(true)
    try {
      const res = await getAvailability({
        barberId: Number(barberId),
        day: dayToBackendLocalDateTime(day),
        stepMinutes: STEP_MINUTES,
      })
      setAvailability(res.data)
    } catch (e) {
      console.error(e)
      setMsg('Error cargando disponibilidad.')
      setAvailability(null)
    } finally {
      setLoadingSlots(false)
    }
  }

  const loadMyAppointments = async () => {
    setMineError(null)
    setLoadingMine(true)
    try {
      const res = await getMyAppointments()
      setMyAppointments(res.data || [])
    } catch (e) {
      console.error(e)
      setMineError('Error cargando tus citas.')
      setMyAppointments([])
    } finally {
      setLoadingMine(false)
    }
  }

  // Auto-cargar disponibilidad cuando ya haya barberId o cambie el día
  useEffect(() => {
    if (!barberId) return
    loadAvailability()
    // Nota: loadAvailability se recrea en cada render; para evitar pelear con deps,
    // lo llamamos así y controlamos por barberId/day.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [barberId, day])

  useEffect(() => {
    loadMyAppointments()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const bookSlot = async (startAt) => {
    setMsg(null)
    try {
      const res = await createAppointment({
        barberId: Number(barberId),
        serviceId: Number(serviceId),
        startAt, // "YYYY-MM-DDTHH:mm:ss"
      })
      setMsg(`Cita creada: id=${res.data.id}`)
      await loadAvailability()
      await loadMyAppointments()
    } catch (e) {
      console.error(e)
      if (e?.response?.status === 409) {
        setMsg('Ya tienes una cita reservada.')
      } else {
        setMsg('No se pudo crear la cita (posible choque o token vencido).')
      }
    }
  }

  const cancelAppointment = async (id) => {
    setMsg(null)
    try {
      await cancelMyAppointment(id)
      setMsg('Cita cancelada.')
      await loadAvailability()
      await loadMyAppointments()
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
        <span className="heroBadge">Barberia</span>
        <h1 className="heroTitle">Reserva tu cita sin perder tiempo</h1>
        <p className="heroSub">
          Elige barbero, servicio y horario. Todo queda confirmado en segundos.
        </p>
      </div>

      <div className="pageHeader">
        <h2>Crear cita</h2>
        <div>
          {isAdmin && (
            <Link className="ghostBtn" to="/admin">
              Ver citas pendientes
            </Link>
          )}
          <button className="ghostBtn" type="button" onClick={logout}>
            Cerrar sesion
          </button>
        </div>
      </div>

      <div className="formGrid">
        <label>Barbero</label>
        <select value={barberId} onChange={(e) => setBarberId(e.target.value)}>
          {barbers
            .filter((b) => b.active)
            .map((b) => (
              <option key={b.id} value={b.id}>
                {b.name}
              </option>
            ))}
        </select>

        <label>Servicio</label>
        <select value={serviceId} onChange={(e) => setServiceId(e.target.value)}>
          {services
            .filter((s) => s.active)
            .map((s) => (
              <option key={s.id} value={s.id}>
                {s.name} ({s.durationMinutes} min)
              </option>
            ))}
        </select>

        <label>Día</label>
        <input type="date" value={day} onChange={(e) => setDay(e.target.value)} />

        <div />
        <button disabled={loadingSlots || !barberId} onClick={loadAvailability}>
          {loadingSlots ? 'Cargando...' : 'Actualizar horarios'}
        </button>
      </div>

      {availability && (
        <div className="slots">
          <div className="slotsHeader">
            <h2>Horarios disponibles</h2>
            <button className="ghostBtn" type="button" onClick={closeAvailability}>
              Ocultar
            </button>
          </div>

          <div className="slotGrid">
            {availability.available.map((dt) => (
              <button className="slotBtn" key={dt} onClick={() => bookSlot(dt)}>
                {dt.substring(11, 16)}
              </button>
            ))}
          </div>
        </div>
      )}

      <div className="appointments">
        <h2>Mis citas pendientes</h2>

        {loadingMine && <p>Cargando tus citas...</p>}
        {mineError && <p className="msg">{mineError}</p>}

        {!loadingMine && !mineError && myAppointments.length === 0 && (
          <p>No tienes citas pendientes.</p>
        )}

        {!loadingMine && !mineError && myAppointments.length > 0 && (
          <div className="apptList">
            {myAppointments.map((appt) => (
              <div className="apptRow" key={appt.id}>
                <div>
                  <div className="apptTitle">
                    {barberNameById(appt.barberId)} - {serviceNameById(appt.serviceId)}
                  </div>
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

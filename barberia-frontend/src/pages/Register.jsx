import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/auth'

export default function Register() {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [error, setError] = useState(null)
  const [success, setSuccess] = useState(null)
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(null)
    setSuccess(null)

    if (password !== confirm) {
      setError('Las contrasenas no coinciden.')
      return
    }

    setLoading(true)
    try {
      await register({ name, email, password })
      setSuccess('Usuario creado. Ahora puedes iniciar sesion.')
      setName('')
      setPassword('')
      setConfirm('')
    } catch (err) {
      setError('No se pudo registrar. Revisa el email o intenta luego.')
    } finally {
      setLoading(false)
    }
  }

  const goLogin = () => {
    navigate('/login', { replace: true })
  }

  return (
    <div className="authPage">
      <div className="authCard">
        <div className="hero heroAuth">
          <span className="heroBadge">Registro</span>
          <h1 className="heroTitle">Crea tu cuenta en minutos</h1>
          <p className="heroSub">Tus datos quedan listos para reservar en segundos.</p>
        </div>

        <form onSubmit={onSubmit} className="authForm">
          <div className="field">
            <label>Nombre</label>
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              type="text"
              minLength={2}
              required
            />
          </div>

          <div className="field">
            <label>Email</label>
            <input
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              type="email"
              required
            />
          </div>

          <div className="field">
            <label>Contraseña</label>
            <input
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              type="password"
              minLength={6}
              required
            />
          </div>

          <div className="field">
            <label>Confirmar contraseña</label>
            <input
              value={confirm}
              onChange={(e) => setConfirm(e.target.value)}
              type="password"
              minLength={6}
              required
            />
          </div>

          <button disabled={loading} type="submit">
            {loading ? 'Creando...' : 'Crear usuario'}
          </button>

          {error && <p className="errorText">{error}</p>}
          {success && (
            <p className="successText">
              {success}{' '}
              <button className="ghostBtn" type="button" onClick={goLogin}>
                Ir a login
              </button>
            </p>
          )}
        </form>

        <div className="divider" />
        <p>
          Ya tienes cuenta? <Link to="/login">Iniciar sesion</Link>
        </p>
      </div>
    </div>
  )
}

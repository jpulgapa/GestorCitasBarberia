import { useState } from 'react'
import { useNavigate } from 'react-router'
import { Link } from 'react-router-dom'
import { login } from '../api/auth'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loginError, setLoginError] = useState(null)
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const onSubmit = async (e) => {
    e.preventDefault()
    setLoginError(null)
    setLoading(true)

    try {
      const res = await login({ email, password })
      const { tokenType, accessToken, role } = res.data

      // Guarda "Bearer <jwt>" para que el interceptor lo mande tal cual
      localStorage.setItem('token', `${tokenType} ${accessToken}`)
      if (role) localStorage.setItem('role', role)

      navigate('/', { replace: true })
    } catch (err) {
      setLoginError('Credenciales inválidas o error de servidor.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="authPage">
      <div className="authCard">
        <div className="hero heroAuth">
          <span className="heroBadge">Acceso</span>
          <h1 className="heroTitle">Vuelve a tu silla favorita</h1>
          <p className="heroSub">Inicia sesion para ver tus reservas y horarios.</p>
        </div>

        <form onSubmit={onSubmit} className="authForm">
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
              required
            />
          </div>

          <button disabled={loading} type="submit">
            {loading ? 'Ingresando...' : 'Ingresar'}
          </button>

          {loginError && <p className="errorText">{loginError}</p>}
        </form>

        <div className="divider" />
        <p>
          No tienes cuenta? <Link to="/register">Crear usuario</Link>
        </p>
      </div>
    </div>
  )
}

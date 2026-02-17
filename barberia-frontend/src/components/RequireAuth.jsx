import { useEffect, useState } from 'react'
import { Navigate } from 'react-router'
import { useLocation } from 'react-router'
import { getMe } from '../api/auth'

export default function RequireAuth({ children }) {
  const location = useLocation()
  const token = localStorage.getItem('token')
  const [ready, setReady] = useState(false)

  useEffect(() => {
    let cancelled = false
    const role = localStorage.getItem('role')

    if (!token || role) {
      setReady(true)
      return () => {}
    }

    ;(async () => {
      try {
        const res = await getMe()
        if (cancelled) return
        if (res?.data?.role) localStorage.setItem('role', res.data.role)
      } catch (e) {
        if (cancelled) return
        localStorage.removeItem('token')
        localStorage.removeItem('role')
      } finally {
        if (!cancelled) setReady(true)
      }
    })()

    return () => {
      cancelled = true
    }
  }, [token])

  if (!token) return <Navigate to="/login" replace state={{ from: location }} />
  if (!ready) return null
  return children
}

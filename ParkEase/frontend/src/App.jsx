import { useCallback, useState } from 'react'
import { CalendarClock, LayoutDashboard, ListChecks, Search, SquareParking } from 'lucide-react'
import { Layout } from './components/Layout'
import { ToastProvider } from './components/Toast'
import { RoleSelect } from './pages/RoleSelect'
import { CustomerOverview } from './pages/customer/CustomerOverview'
import { FindParking } from './pages/customer/FindParking'
import { MyReservations } from './pages/customer/MyReservations'
import { AdminOverview } from './pages/admin/AdminOverview'
import { ManageSpots } from './pages/admin/ManageSpots'
import { AdminReservations } from './pages/admin/AdminReservations'

const NAV = {
  customer: [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'find', label: 'Find Parking', icon: Search },
    { id: 'reservations', label: 'My Reservations', icon: CalendarClock },
  ],
  admin: [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'spots', label: 'Parking Spots', icon: SquareParking },
    { id: 'reservations', label: 'Reservations', icon: ListChecks },
  ],
}

export default function App() {
  const [role, setRole] = useState(() => localStorage.getItem('parkease-role'))
  const [page, setPage] = useState('overview')
  // Increased after every successful change, so every screen re-fetches fresh data from Java.
  const [refreshKey, setRefreshKey] = useState(0)
  const refresh = useCallback(() => setRefreshKey((k) => k + 1), [])

  const chooseRole = (r) => {
    localStorage.setItem('parkease-role', r)
    setRole(r)
    setPage('overview')
  }
  const exit = () => {
    localStorage.removeItem('parkease-role')
    setRole(null)
  }

  if (!role) return <RoleSelect onSelect={chooseRole} />

  const props = { refreshKey, onChanged: refresh, onNavigate: setPage }
  const pages = {
    customer: {
      overview: <CustomerOverview {...props} />,
      find: <FindParking {...props} />,
      reservations: <MyReservations {...props} />,
    },
    admin: {
      overview: <AdminOverview {...props} />,
      spots: <ManageSpots {...props} />,
      reservations: <AdminReservations {...props} />,
    },
  }

  return (
    <ToastProvider>
      <Layout
        role={role}
        navItems={NAV[role]}
        page={page}
        onNavigate={setPage}
        onSwitchRole={chooseRole}
        onExit={exit}
        refreshKey={refreshKey}
      >
        {pages[role][page]}
      </Layout>
    </ToastProvider>
  )
}

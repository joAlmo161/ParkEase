import { Activity, CalendarCheck, CircleCheck, Clock, SquareParking, Wallet, Wrench, Car } from 'lucide-react'
import { dashboardApi } from '../../api/parkease'
import { useApi } from '../../api/useApi'
import { PARKING_TYPES, SPOT_STATUSES } from '../../constants'
import { ActivityFeed } from '../../components/ActivityFeed'
import { Button, Card, CardHeader, ErrorBanner, PageHeader, Spinner, StatCard, TypeIcon } from '../../components/ui'
import { formatSAR } from '../../utils/format'

export function AdminOverview({ refreshKey, onNavigate }) {
  const { data, loading, error, reload } = useApi(
    () => Promise.all([dashboardApi.stats(), dashboardApi.activity()]),
    [refreshKey],
  )

  if (loading && !data) return <Spinner label="Loading dashboard…" />
  if (error && !data) return <ErrorBanner message={error} onRetry={reload} />

  const [stats, activity] = data
  const counts = {
    AVAILABLE: stats.availableSpots,
    RESERVED: stats.reservedSpots,
    OCCUPIED: stats.occupiedSpots,
    MAINTENANCE: stats.maintenanceSpots,
  }

  return (
    <>
      <PageHeader
        title="Parking overview"
        subtitle="Live figures calculated by the ParkEase backend."
        actions={<Button icon={SquareParking} onClick={() => onNavigate('spots')}>Manage spots</Button>}
      />

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-5">
        <StatCard label="Total spots" value={stats.totalSpots} icon={SquareParking} accent="bg-blue-50 text-brand" />
        <StatCard label="Available" value={stats.availableSpots} icon={CircleCheck} accent="bg-green-50 text-green-600" />
        <StatCard label="Reserved" value={stats.reservedSpots} icon={Clock} accent="bg-amber-50 text-amber-600" />
        <StatCard label="Occupied" value={stats.occupiedSpots} icon={Car} accent="bg-red-50 text-red-600" />
        <StatCard label="Maintenance" value={stats.maintenanceSpots} icon={Wrench} accent="bg-slate-100 text-slate-500" />
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-5">
        <div className="space-y-6 lg:col-span-3">
          <Card>
            <CardHeader title="Occupancy" subtitle={`${stats.occupancyRate}% of spots are reserved or occupied`} />
            <div className="p-5">
              <div className="flex h-3 overflow-hidden rounded-full bg-slate-100">
                {SPOT_STATUSES.map((s) => (
                  <div key={s.value} className={s.dot} style={{ width: `${(counts[s.value] / Math.max(stats.totalSpots, 1)) * 100}%` }} title={`${s.label}: ${counts[s.value]}`} />
                ))}
              </div>
              <div className="mt-4 flex flex-wrap gap-x-6 gap-y-2">
                {SPOT_STATUSES.map((s) => (
                  <span key={s.value} className="flex items-center gap-2 text-sm text-slate-600">
                    <span className={`h-2.5 w-2.5 rounded-full ${s.dot}`} />{s.label}
                    <span className="font-semibold text-slate-900">{counts[s.value]}</span>
                  </span>
                ))}
              </div>
            </div>
          </Card>

          <Card>
            <CardHeader title="Spots by type" subtitle="Available / total" />
            <div className="grid gap-px bg-slate-100 sm:grid-cols-2">
              {PARKING_TYPES.map((t) => (
                <div key={t.value} className="flex items-center gap-3 bg-white px-5 py-4">
                  <TypeIcon type={t.value} size="sm" />
                  <p className="flex-1 text-sm font-medium text-slate-700">{t.label}</p>
                  <p className="text-sm text-slate-500">
                    <span className="font-semibold text-slate-900">{stats.availableByType[t.value]}</span> / {stats.spotsByType[t.value]}
                  </p>
                </div>
              ))}
            </div>
          </Card>

          <div className="grid gap-4 sm:grid-cols-2">
            <StatCard label="Active reservations" value={stats.activeReservations} icon={CalendarCheck} accent="bg-cyan-50 text-cyan-600"
              hint={`${stats.completedReservations} completed · ${stats.cancelledReservations} cancelled`} />
            <StatCard label="Revenue (completed)" value={formatSAR(stats.completedRevenue)} icon={Wallet} accent="bg-blue-50 text-brand"
              hint="Sum of completed reservations" />
          </div>
        </div>

        <Card className="lg:col-span-2">
          <CardHeader icon={Activity} title="Recent activity" subtitle="Recorded by AdminDashboardObserver" />
          <ActivityFeed entries={activity.adminActivity} limit={10} emptyMessage="Status changes of any spot will appear here." />
        </Card>
      </div>
    </>
  )
}

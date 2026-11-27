import { CalendarClock, Clock, Radio, Search, SquareParking } from 'lucide-react'
import { dashboardApi, reservationsApi } from '../../api/parkease'
import { useApi } from '../../api/useApi'
import { PARKING_TYPES } from '../../constants'
import { ActivityFeed } from '../../components/ActivityFeed'
import { Button, Card, CardHeader, EmptyState, ErrorBanner, PageHeader, ReservationBadge, Spinner, TypeIcon } from '../../components/ui'
import { formatDateTime, formatSAR, formatTime } from '../../utils/format'

export function CustomerOverview({ refreshKey, onNavigate }) {
  const { data, loading, error, reload } = useApi(
    () => Promise.all([dashboardApi.stats(), dashboardApi.activity(), reservationsApi.list('mine')]),
    [refreshKey],
  )

  if (loading && !data) return <Spinner label="Loading your dashboard…" />
  if (error && !data) return <ErrorBanner message={error} onRetry={reload} />

  const [stats, activity, reservations] = data
  const current = reservations.filter((r) => r.status === 'ACTIVE' || r.status === 'CHECKED_IN')

  return (
    <>
      <PageHeader
        title="Good to see you"
        subtitle="Here is what is happening in the car park right now."
        actions={<Button icon={Search} onClick={() => onNavigate('find')}>Find parking</Button>}
      />

      <div className="grid gap-4 lg:grid-cols-3">
        <Card className="relative overflow-hidden bg-navy p-6 text-white lg:col-span-1">
          <SquareParking size={120} className="absolute -bottom-6 -right-6 text-white/5" />
          <p className="text-sm text-slate-300">Spots available now</p>
          <p className="mt-2 text-5xl font-semibold tracking-tight">
            {stats.availableSpots}<span className="text-2xl text-slate-400"> / {stats.totalSpots}</span>
          </p>
          <div className="mt-5 h-2 overflow-hidden rounded-full bg-white/10">
            <div className="h-full rounded-full bg-available" style={{ width: `${(stats.availableSpots / Math.max(stats.totalSpots, 1)) * 100}%` }} />
          </div>
          <p className="mt-2 text-xs text-slate-400">{stats.occupancyRate}% of the car park is in use</p>
        </Card>

        <div className="grid grid-cols-2 gap-4 lg:col-span-2">
          {PARKING_TYPES.map((t) => (
            <Card key={t.value} className="flex items-center gap-4 p-5">
              <TypeIcon type={t.value} />
              <div>
                <p className="text-sm text-slate-500">{t.label}</p>
                <p className="text-xl font-semibold text-slate-900">
                  {stats.availableByType[t.value]} <span className="text-sm font-normal text-slate-400">of {stats.spotsByType[t.value]} free</span>
                </p>
              </div>
            </Card>
          ))}
        </div>
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-5">
        <Card className="lg:col-span-3">
          <CardHeader icon={CalendarClock} title="Your current reservations"
            action={<Button variant="ghost" size="sm" onClick={() => onNavigate('reservations')}>View all</Button>} />
          {current.length === 0 ? (
            <EmptyState icon={CalendarClock} title="No active reservation" message="Book a spot and it will show up here."
              action={<Button size="sm" onClick={() => onNavigate('find')}>Book now</Button>} />
          ) : (
            <ul className="divide-y divide-slate-100">
              {current.map((r) => (
                <li key={r.id} className="flex items-center gap-4 px-5 py-4">
                  <TypeIcon type={r.parkingType} size="sm" />
                  <div className="flex-1">
                    <p className="text-sm font-semibold text-slate-900">Spot {r.spotNumber} <span className="font-normal text-slate-400">· {r.code}</span></p>
                    <p className="flex items-center gap-1 text-xs text-slate-500"><Clock size={12} />{formatDateTime(r.startTime)} – {formatTime(r.endTime)}</p>
                  </div>
                  <ReservationBadge status={r.status} />
                  <p className="w-20 text-right text-sm font-semibold text-slate-900">{formatSAR(r.totalPrice)}</p>
                </li>
              ))}
            </ul>
          )}
        </Card>

        <Card className="lg:col-span-2">
          <CardHeader icon={Radio} title="Availability updates" subtitle="Recorded by CustomerDashboardObserver" />
          <ActivityFeed entries={activity.customerUpdates} limit={6} emptyMessage="You will see spots that become free or get taken here." />
        </Card>
      </div>
    </>
  )
}

import { useState } from 'react'
import { CalendarClock, CalendarX, Clock, History, Search, Sparkles } from 'lucide-react'
import { reservationsApi } from '../../api/parkease'
import { getErrorMessage } from '../../api/client'
import { useApi } from '../../api/useApi'
import { Button, Card, ConfirmDialog, EmptyState, ErrorBanner, PageHeader, ReservationBadge, Spinner, TypeIcon } from '../../components/ui'
import { useToast } from '../../components/Toast'
import { formatDateTime, formatSAR, formatTime } from '../../utils/format'

const CURRENT = ['ACTIVE', 'CHECKED_IN']

export function MyReservations({ refreshKey, onChanged, onNavigate }) {
  const toast = useToast()
  const [tab, setTab] = useState('current')
  const [toCancel, setToCancel] = useState(null)
  const [cancelling, setCancelling] = useState(false)
  const [cancelError, setCancelError] = useState(null)
  const { data, loading, error, reload } = useApi(() => reservationsApi.list('mine'), [refreshKey])

  const current = data?.filter((r) => CURRENT.includes(r.status)) ?? []
  const previous = data?.filter((r) => !CURRENT.includes(r.status)) ?? []
  const list = tab === 'current' ? current : previous

  const cancel = async () => {
    setCancelling(true)
    setCancelError(null)
    try {
      await reservationsApi.cancel(toCancel.id)
      toast(`Reservation ${toCancel.code} cancelled. Spot ${toCancel.spotNumber} is available again.`)
      setToCancel(null)
      onChanged()
    } catch (e) {
      setCancelError(getErrorMessage(e))
    } finally {
      setCancelling(false)
    }
  }

  return (
    <>
      <PageHeader
        title="My reservations"
        subtitle="Your current bookings and parking history."
        actions={<Button icon={Search} onClick={() => onNavigate('find')}>Book a spot</Button>}
      />

      <div className="mb-5 inline-flex rounded-lg bg-slate-100 p-1">
        {[['current', `Current (${current.length})`], ['previous', `Previous (${previous.length})`]].map(([id, label]) => (
          <button key={id} onClick={() => setTab(id)}
            className={`rounded-md px-4 py-1.5 text-sm font-medium ${tab === id ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      <ErrorBanner message={error} onRetry={reload} />

      {loading && !data ? (
        <Spinner label="Loading reservations…" />
      ) : list.length === 0 ? (
        <Card>
          {tab === 'current'
            ? <EmptyState icon={CalendarClock} title="No current reservations" message="When you book a spot it will appear here."
                action={<Button onClick={() => onNavigate('find')}>Find parking</Button>} />
            : <EmptyState icon={History} title="No previous reservations" message="Completed and cancelled bookings will appear here." />}
        </Card>
      ) : (
        <div className="space-y-3">
          {list.map((r) => (
            <Card key={r.id} className="flex flex-col gap-4 p-5 sm:flex-row sm:items-center">
              <div className="flex flex-1 items-center gap-4">
                <TypeIcon type={r.parkingType} />
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <p className="text-base font-semibold text-slate-900">Spot {r.spotNumber}</p>
                    <ReservationBadge status={r.status} />
                    {r.peakHour && <span className="inline-flex items-center gap-1 text-xs text-amber-700"><Sparkles size={12} />Peak</span>}
                  </div>
                  <p className="mt-1 flex items-center gap-1.5 text-sm text-slate-500">
                    <Clock size={14} /> {formatDateTime(r.startTime)} – {formatTime(r.endTime)} · {r.hours} h
                  </p>
                  <p className="mt-0.5 text-xs text-slate-400">{r.code}</p>
                </div>
              </div>
              <div className="flex items-center justify-between gap-4 sm:justify-end">
                <p className="text-lg font-semibold text-slate-900">{formatSAR(r.totalPrice)}</p>
                {r.status === 'ACTIVE' && (
                  <Button variant="secondary" size="sm" icon={CalendarX} onClick={() => { setCancelError(null); setToCancel(r) }}>
                    Cancel
                  </Button>
                )}
                {r.status === 'CHECKED_IN' && <span className="text-xs text-slate-500">Parked now</span>}
              </div>
            </Card>
          ))}
        </div>
      )}

      <ConfirmDialog
        open={!!toCancel}
        title="Cancel this reservation?"
        message={toCancel && `Reservation ${toCancel.code} for spot ${toCancel.spotNumber} will be cancelled and the spot released for other drivers.`}
        confirmLabel="Cancel reservation"
        variant="danger"
        loading={cancelling}
        error={cancelError}
        onConfirm={cancel}
        onClose={() => setToCancel(null)}
      />
    </>
  )
}

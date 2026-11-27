import { useState } from 'react'
import { CircleCheck, Inbox, LogIn, RefreshCw, Sparkles } from 'lucide-react'
import { reservationsApi } from '../../api/parkease'
import { getErrorMessage } from '../../api/client'
import { useApi } from '../../api/useApi'
import { Button, Card, ConfirmDialog, EmptyState, ErrorBanner, PageHeader, ReservationBadge, Spinner, TypeIcon } from '../../components/ui'
import { useToast } from '../../components/Toast'
import { formatDateTime, formatSAR } from '../../utils/format'

const TABS = [
  { id: 'ALL', label: 'All' },
  { id: 'ACTIVE', label: 'Reserved' },
  { id: 'CHECKED_IN', label: 'Checked in' },
  { id: 'COMPLETED', label: 'Completed' },
  { id: 'CANCELLED', label: 'Cancelled' },
]

const ACTIONS = {
  checkIn: {
    title: 'Confirm arrival?', confirmLabel: 'Confirm arrival', variant: 'primary',
    message: (r) => `The driver for ${r.code} has arrived. Spot ${r.spotNumber} will change from Reserved to Occupied.`,
    run: (r) => reservationsApi.checkIn(r.id), done: (r) => `${r.code} checked in. Spot ${r.spotNumber} is now Occupied.`,
  },
  complete: {
    title: 'Mark as completed?', confirmLabel: 'Complete reservation', variant: 'success',
    message: (r) => `Parking for ${r.code} is finished. Spot ${r.spotNumber} will become Available again.`,
    run: (r) => reservationsApi.complete(r.id), done: (r) => `${r.code} completed. Spot ${r.spotNumber} is Available.`,
  },
}

export function AdminReservations({ refreshKey, onChanged }) {
  const toast = useToast()
  const [tab, setTab] = useState('ALL')
  const [pending, setPending] = useState(null)   // { kind, reservation }
  const [working, setWorking] = useState(false)
  const [actionError, setActionError] = useState(null)
  const { data, loading, error, reload } = useApi(() => reservationsApi.list(), [refreshKey])

  const list = (data ?? []).filter((r) => tab === 'ALL' || r.status === tab)
  const count = (id) => (data ?? []).filter((r) => id === 'ALL' || r.status === id).length

  const run = async () => {
    const action = ACTIONS[pending.kind]
    setWorking(true)
    setActionError(null)
    try {
      const updated = await action.run(pending.reservation)
      toast(action.done(updated))
      setPending(null)
      onChanged()
    } catch (e) {
      setActionError(getErrorMessage(e))
    } finally {
      setWorking(false)
    }
  }

  const ask = (kind, reservation) => { setActionError(null); setPending({ kind, reservation }) }

  return (
    <>
      <PageHeader title="Reservations" subtitle="Confirm arrivals and complete finished stays."
        actions={<Button variant="secondary" icon={RefreshCw} onClick={reload}>Refresh</Button>} />

      <Card>
        <div className="flex gap-1 overflow-x-auto border-b border-slate-100 px-4 pt-3">
          {TABS.map((t) => (
            <button key={t.id} onClick={() => setTab(t.id)}
              className={`whitespace-nowrap border-b-2 px-3 pb-3 text-sm font-medium ${tab === t.id ? 'border-brand text-brand' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
              {t.label} <span className="ml-1 rounded-full bg-slate-100 px-1.5 py-0.5 text-xs text-slate-500">{count(t.id)}</span>
            </button>
          ))}
        </div>

        {error && <div className="p-4"><ErrorBanner message={error} onRetry={reload} /></div>}

        {loading && !data ? (
          <Spinner label="Loading reservations…" />
        ) : list.length === 0 ? (
          <EmptyState icon={Inbox} title="No reservations here" message="Reservations in this status will be listed here." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[900px] text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-left text-xs font-medium uppercase tracking-wider text-slate-500">
                  <th className="px-5 py-3">Reservation</th>
                  <th className="px-5 py-3">Customer</th>
                  <th className="px-5 py-3">Spot</th>
                  <th className="px-5 py-3">Start</th>
                  <th className="px-5 py-3">Total</th>
                  <th className="px-5 py-3">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {list.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-50/60">
                    <td className="px-5 py-3 font-semibold text-slate-900">{r.code}</td>
                    <td className="px-5 py-3 text-slate-700">{r.customerName}</td>
                    <td className="px-5 py-3">
                      <div className="flex items-center gap-2"><TypeIcon type={r.parkingType} size="sm" /><span className="font-medium text-slate-800">{r.spotNumber}</span></div>
                    </td>
                    <td className="px-5 py-3 text-slate-600">{formatDateTime(r.startTime)}<span className="text-slate-400"> · {r.hours} h</span></td>
                    <td className="px-5 py-3">
                      <p className="font-medium text-slate-900">{formatSAR(r.totalPrice)}</p>
                      {r.peakHour && <p className="flex items-center gap-1 text-xs text-amber-700"><Sparkles size={11} />Peak pricing</p>}
                    </td>
                    <td className="px-5 py-3"><ReservationBadge status={r.status} /></td>
                    <td className="px-5 py-3 text-right">
                      {r.status === 'ACTIVE' && <Button size="sm" variant="secondary" icon={LogIn} onClick={() => ask('checkIn', r)}>Confirm arrival</Button>}
                      {r.status === 'CHECKED_IN' && <Button size="sm" variant="success" icon={CircleCheck} onClick={() => ask('complete', r)}>Complete</Button>}
                      {(r.status === 'COMPLETED' || r.status === 'CANCELLED') && <span className="text-xs text-slate-400">No actions</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <ConfirmDialog
        open={!!pending}
        title={pending && ACTIONS[pending.kind].title}
        message={pending && ACTIONS[pending.kind].message(pending.reservation)}
        confirmLabel={pending && ACTIONS[pending.kind].confirmLabel}
        variant={pending ? ACTIONS[pending.kind].variant : 'primary'}
        loading={working}
        error={actionError}
        onConfirm={run}
        onClose={() => setPending(null)}
      />
    </>
  )
}

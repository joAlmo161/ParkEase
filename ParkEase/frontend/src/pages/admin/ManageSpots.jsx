import { useState } from 'react'
import { ArrowRight, Pencil, Plus, RefreshCw, SearchX, Settings2, Trash2 } from 'lucide-react'
import { spotsApi } from '../../api/parkease'
import { getErrorMessage } from '../../api/client'
import { useApi } from '../../api/useApi'
import { PARKING_TYPES, SPOT_STATUSES } from '../../constants'
import { Button, Card, ConfirmDialog, EmptyState, ErrorBanner, Field, inputClass, Modal, PageHeader, Select, Spinner, StatusBadge, TypeIcon } from '../../components/ui'
import { useToast } from '../../components/Toast'
import { formatSAR } from '../../utils/format'

const STATUS_ACTIONS = [
  { action: 'START_MAINTENANCE', label: 'Start maintenance', from: 'AVAILABLE', to: 'MAINTENANCE' },
  { action: 'FINISH_MAINTENANCE', label: 'Finish maintenance', from: 'MAINTENANCE', to: 'AVAILABLE' },
  { action: 'CONFIRM_ARRIVAL', label: 'Confirm arrival', from: 'RESERVED', to: 'OCCUPIED' },
  { action: 'COMPLETE_PARKING', label: 'Complete parking', from: 'OCCUPIED', to: 'AVAILABLE' },
]

export function ManageSpots({ refreshKey, onChanged }) {
  const toast = useToast()
  const [type, setType] = useState('')
  const [status, setStatus] = useState('')
  const [form, setForm] = useState(null)        // null | { mode: 'create' } | { mode: 'edit', spot }
  const [statusSpot, setStatusSpot] = useState(null)
  const [toDelete, setToDelete] = useState(null)
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState(null)

  const { data: spots, loading, error, reload } = useApi(() => spotsApi.list({ type, status }), [type, status, refreshKey])

  const remove = async () => {
    setDeleting(true)
    setDeleteError(null)
    try {
      await spotsApi.remove(toDelete.id)
      toast(`Spot ${toDelete.spotNumber} deleted.`)
      setToDelete(null)
      onChanged()
    } catch (e) {
      setDeleteError(getErrorMessage(e))
    } finally {
      setDeleting(false)
    }
  }

  return (
    <>
      <PageHeader
        title="Parking spots"
        subtitle="Add, edit and remove spots, and move them between statuses."
        actions={
          <>
            <Button variant="secondary" icon={RefreshCw} onClick={reload}>Refresh</Button>
            <Button icon={Plus} onClick={() => setForm({ mode: 'create' })}>Add spot</Button>
          </>
        }
      />

      <Card>
        <div className="flex flex-col gap-3 border-b border-slate-100 p-4 sm:flex-row">
          <Select aria-label="Filter by type" className="sm:w-52" value={type} onChange={setType}
            options={[{ value: '', label: 'All types' }, ...PARKING_TYPES]} />
          <Select aria-label="Filter by status" className="sm:w-52" value={status} onChange={setStatus}
            options={[{ value: '', label: 'All statuses' }, ...SPOT_STATUSES]} />
          <p className="self-center text-sm text-slate-500 sm:ml-auto">{spots?.length ?? 0} spots</p>
        </div>

        {error && <div className="p-4"><ErrorBanner message={error} onRetry={reload} /></div>}

        {loading && !spots ? (
          <Spinner label="Loading spots…" />
        ) : spots?.length === 0 ? (
          <EmptyState icon={SearchX} title="No spots found" message="Change the filters or add a new spot." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[760px] text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-left text-xs font-medium uppercase tracking-wider text-slate-500">
                  <th className="px-5 py-3">Spot</th>
                  <th className="px-5 py-3">Type</th>
                  <th className="px-5 py-3">Hourly price</th>
                  <th className="px-5 py-3">Status</th>
                  <th className="px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {spots?.map((spot) => (
                  <tr key={spot.id} className="hover:bg-slate-50/60">
                    <td className="px-5 py-3">
                      <p className="font-semibold text-slate-900">{spot.spotNumber}</p>
                      <p className="text-xs text-slate-400">ID {spot.id}</p>
                    </td>
                    <td className="px-5 py-3">
                      <div className="flex items-center gap-2.5"><TypeIcon type={spot.type} size="sm" /><span className="text-slate-700">{spot.typeLabel}</span></div>
                    </td>
                    <td className="px-5 py-3 font-medium text-slate-800">{formatSAR(spot.hourlyPrice)}</td>
                    <td className="px-5 py-3"><StatusBadge status={spot.status} label={spot.statusLabel} /></td>
                    <td className="px-5 py-3">
                      <div className="flex justify-end gap-1.5">
                        <Button size="sm" variant="secondary" icon={Settings2} onClick={() => setStatusSpot(spot)}>Status</Button>
                        <Button size="sm" variant="ghost" icon={Pencil} onClick={() => setForm({ mode: 'edit', spot })} aria-label={`Edit ${spot.spotNumber}`} />
                        <Button size="sm" variant="ghost" icon={Trash2} disabled={!spot.canBeDeleted}
                          title={spot.canBeDeleted ? 'Delete spot' : `A ${spot.statusLabel.toLowerCase()} spot cannot be deleted`}
                          onClick={() => { setDeleteError(null); setToDelete(spot) }} aria-label={`Delete ${spot.spotNumber}`}
                          className="hover:!bg-red-50 hover:!text-red-600" />
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {form && <SpotFormModal form={form} onClose={() => setForm(null)} onSaved={(msg) => { setForm(null); toast(msg); onChanged() }} />}
      {statusSpot && <StatusModal spot={statusSpot} onClose={() => setStatusSpot(null)} onChanged={(msg) => { setStatusSpot(null); toast(msg); onChanged() }} />}

      <ConfirmDialog
        open={!!toDelete}
        title={`Delete spot ${toDelete?.spotNumber}?`}
        message="The spot will be removed from the car park. Past reservations for it stay in the history."
        confirmLabel="Delete spot"
        variant="danger"
        loading={deleting}
        error={deleteError}
        onConfirm={remove}
        onClose={() => setToDelete(null)}
      />
    </>
  )
}

/** Add or edit a spot. New spots are built in Java by the Factory Method creators. */
function SpotFormModal({ form, onClose, onSaved }) {
  const editing = form.mode === 'edit'
  const [type, setType] = useState(editing ? form.spot.type : 'REGULAR')
  const [spotNumber, setSpotNumber] = useState(editing ? form.spot.spotNumber : '')
  const [price, setPrice] = useState(editing ? String(form.spot.hourlyPrice) : '')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState(null)

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    setError(null)
    const hourlyPrice = price === '' ? null : Number(price)
    try {
      const spot = editing
        ? await spotsApi.update(form.spot.id, { spotNumber, hourlyPrice })
        : await spotsApi.create({ type, spotNumber, hourlyPrice })
      onSaved(editing ? `Spot ${spot.spotNumber} updated.` : `${spot.typeLabel} spot ${spot.spotNumber} created at ${formatSAR(spot.hourlyPrice)}/h.`)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  return (
    <Modal open onClose={onClose} title={editing ? `Edit spot ${form.spot.spotNumber}` : 'Add a parking spot'}
      subtitle={editing ? 'Update the basic details of this spot.' : 'The spot starts as Available.'}
      footer={<><Button variant="secondary" onClick={onClose}>Cancel</Button><Button type="submit" form="spot-form" loading={saving}>{editing ? 'Save changes' : 'Create spot'}</Button></>}>
      <form id="spot-form" onSubmit={save} className="space-y-4">
        {editing ? (
          <Field label="Parking type" hint="The type cannot be changed. Delete and re-create the spot instead.">
            <input className={`${inputClass} bg-slate-50 text-slate-500`} value={form.spot.typeLabel} disabled />
          </Field>
        ) : (
          <Field label="Parking type">
            <div className="grid grid-cols-2 gap-2">
              {PARKING_TYPES.map((t) => (
                <button type="button" key={t.value} onClick={() => setType(t.value)} aria-label={t.label} aria-pressed={type === t.value}
                  className={`flex items-center gap-2.5 rounded-lg p-2.5 text-left text-sm ring-1 ring-inset ${type === t.value ? 'bg-blue-50/60 ring-2 ring-brand' : 'ring-slate-200 hover:bg-slate-50'}`}>
                  <TypeIcon type={t.value} size="sm" /><span className="font-medium text-slate-700">{t.label}</span>
                </button>
              ))}
            </div>
          </Field>
        )}
        <Field label="Spot number" hint="One letter and two digits, e.g. E01.">
          <input className={inputClass} value={spotNumber} onChange={(e) => setSpotNumber(e.target.value)} placeholder="E01" maxLength={3} required autoFocus />
        </Field>
        <Field label="Hourly price (SAR)" hint={editing ? `Default for this type: ${formatSAR(form.spot.defaultHourlyPrice)}` : 'Leave empty to use the default price for this type.'}>
          <input className={inputClass} type="number" min="1" max="500" step="0.5" value={price} onChange={(e) => setPrice(e.target.value)} placeholder="Default" />
        </Field>
        <ErrorBanner message={error} />
      </form>
    </Modal>
  )
}

/** All actions are offered; the Java State classes accept or refuse them. */
function StatusModal({ spot, onClose, onChanged }) {
  const [busy, setBusy] = useState(null)
  const [error, setError] = useState(null)

  const run = async (item) => {
    setBusy(item.action)
    setError(null)
    try {
      const updated = await spotsApi.changeStatus(spot.id, item.action)
      onChanged(`Spot ${updated.spotNumber} is now ${updated.statusLabel}.`)
    } catch (e) {
      setError(getErrorMessage(e))
    } finally {
      setBusy(null)
    }
  }

  return (
    <Modal open onClose={onClose} title={`Change status of ${spot.spotNumber}`} width="max-w-md"
      subtitle="Each status only allows certain changes. Invalid ones are refused by the server.">
      <div className="mb-4 flex items-center justify-between rounded-xl bg-slate-50 px-4 py-3">
        <span className="text-sm text-slate-500">Current status</span>
        <StatusBadge status={spot.status} label={spot.statusLabel} />
      </div>
      <div className="space-y-2">
        {STATUS_ACTIONS.map((item) => (
          <button key={item.action} onClick={() => run(item)} disabled={!!busy}
            className="flex w-full items-center justify-between gap-3 rounded-xl px-4 py-3 text-left ring-1 ring-inset ring-slate-200 transition-colors hover:bg-slate-50 disabled:opacity-60">
            <span className="text-sm font-medium text-slate-800">{item.label}</span>
            <span className="flex items-center gap-1.5">
              <StatusBadge status={item.from} /><ArrowRight size={12} className="text-slate-400" /><StatusBadge status={item.to} />
            </span>
          </button>
        ))}
      </div>
      {error && <div className="mt-4"><ErrorBanner message={error} /></div>}
    </Modal>
  )
}

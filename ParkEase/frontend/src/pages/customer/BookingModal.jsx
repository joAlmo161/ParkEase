import { useEffect, useState } from 'react'
import { CalendarClock, CircleCheck, Clock, Info, Minus, Plus, Sparkles } from 'lucide-react'
import { reservationsApi } from '../../api/parkease'
import { getErrorMessage } from '../../api/client'
import { Button, ErrorBanner, Field, inputClass, Modal, StatusBadge, TypeIcon } from '../../components/ui'
import { useToast } from '../../components/Toast'
import { defaultStartTime, formatSAR, formatTime } from '../../utils/format'

/** Spot details + booking form. The price shown is calculated by the Java backend (Strategy pattern). */
export function BookingModal({ spot, onClose, onBooked }) {
  const toast = useToast()
  const [startTime, setStartTime] = useState(defaultStartTime)
  const [hours, setHours] = useState(2)
  const [quote, setQuote] = useState(null)
  const [quoteError, setQuoteError] = useState(null)
  const [quoting, setQuoting] = useState(false)
  const [booking, setBooking] = useState(false)
  const [bookError, setBookError] = useState(null)

  const canBook = spot?.status === 'AVAILABLE'

  // Ask Java for a price every time the inputs change (small delay to avoid a request per keystroke).
  useEffect(() => {
    if (!spot || !canBook) return
    setQuoting(true)
    const timer = setTimeout(() => {
      reservationsApi
        .quote({ spotId: spot.id, hours: Number(hours), startTime })
        .then((q) => { setQuote(q); setQuoteError(null) })
        .catch((e) => { setQuote(null); setQuoteError(getErrorMessage(e)) })
        .finally(() => setQuoting(false))
    }, 250)
    return () => clearTimeout(timer)
  }, [spot, canBook, hours, startTime])

  const confirm = async () => {
    setBooking(true)
    setBookError(null)
    try {
      const reservation = await reservationsApi.book({ spotId: spot.id, hours: Number(hours), startTime })
      toast(`Reservation ${reservation.code} confirmed for spot ${reservation.spotNumber}.`)
      onBooked(reservation)
    } catch (e) {
      setBookError(getErrorMessage(e))
    } finally {
      setBooking(false)
    }
  }

  if (!spot) return null

  return (
    <Modal
      open
      onClose={onClose}
      width="max-w-2xl"
      title={`Spot ${spot.spotNumber}`}
      subtitle={`${spot.typeLabel} parking`}
      footer={
        canBook ? (
          <>
            <Button variant="secondary" onClick={onClose}>Cancel</Button>
            <Button icon={CircleCheck} loading={booking} disabled={!quote || quoting} onClick={confirm}>
              Confirm reservation{quote ? ` · ${formatSAR(quote.totalPrice)}` : ''}
            </Button>
          </>
        ) : (
          <Button variant="secondary" onClick={onClose}>Close</Button>
        )
      }
    >
      <div className="grid gap-6 md:grid-cols-5">
        {/* Spot details */}
        <div className="md:col-span-2">
          <div className="flex items-center gap-3">
            <TypeIcon type={spot.type} />
            <div>
              <p className="text-2xl font-semibold text-slate-900">{spot.spotNumber}</p>
              <StatusBadge status={spot.status} label={spot.statusLabel} />
            </div>
          </div>
          <dl className="mt-5 space-y-3 text-sm">
            <div className="flex justify-between"><dt className="text-slate-500">Type</dt><dd className="font-medium text-slate-800">{spot.typeLabel}</dd></div>
            <div className="flex justify-between"><dt className="text-slate-500">Hourly rate</dt><dd className="font-medium text-slate-800">{formatSAR(spot.hourlyPrice)}</dd></div>
          </dl>
          <p className="mt-5 text-xs font-semibold uppercase tracking-wider text-slate-400">Features</p>
          <ul className="mt-2 space-y-1.5 text-sm text-slate-600">
            {spot.features.map((f) => (
              <li key={f} className="flex items-center gap-2"><span className="h-1.5 w-1.5 rounded-full bg-cyan" />{f}</li>
            ))}
          </ul>
        </div>

        {/* Booking form */}
        <div className="md:col-span-3">
          {!canBook ? (
            <div className="flex h-full flex-col items-center justify-center rounded-xl bg-slate-50 p-6 text-center">
              <Info size={22} className="text-slate-400" />
              <p className="mt-2 text-sm font-medium text-slate-700">This spot is {spot.statusLabel.toLowerCase()}</p>
              <p className="mt-1 text-sm text-slate-500">Only available spots can be booked. Choose another spot from the list.</p>
            </div>
          ) : (
            <div className="space-y-4">
              <Field label="Start time" hint="Peak hours are 5 PM – 9 PM (+25%).">
                <input type="datetime-local" value={startTime} onChange={(e) => setStartTime(e.target.value)} className={inputClass} />
              </Field>
              <Field label="Duration">
                <div className="flex items-center gap-2">
                  <Button variant="secondary" aria-label="Fewer hours" onClick={() => setHours((h) => Math.max(1, h - 1))} className="w-10 !px-0"><Minus size={16} /></Button>
                  <div className="flex h-10 flex-1 items-center justify-center rounded-lg ring-1 ring-inset ring-slate-200 text-sm font-medium">
                    {hours} {hours === 1 ? 'hour' : 'hours'}
                  </div>
                  <Button variant="secondary" aria-label="More hours" onClick={() => setHours((h) => Math.min(24, h + 1))} className="w-10 !px-0"><Plus size={16} /></Button>
                </div>
              </Field>

              <PriceBreakdown quote={quote} loading={quoting} error={quoteError} />
              <ErrorBanner message={bookError} />
            </div>
          )}
        </div>
      </div>
    </Modal>
  )
}

function PriceBreakdown({ quote, loading, error }) {
  if (error) return <ErrorBanner message={error} />
  if (!quote) {
    return <div className="h-40 animate-pulse rounded-xl bg-slate-100" />
  }
  return (
    <div className={`rounded-xl border border-slate-200 bg-slate-50/60 p-4 transition-opacity ${loading ? 'opacity-60' : ''}`}>
      <div className="flex items-center justify-between">
        <p className="text-sm font-semibold text-slate-900">Price breakdown</p>
        {quote.peakHour && (
          <span className="inline-flex items-center gap-1 rounded-full bg-amber-100 px-2 py-0.5 text-xs font-medium text-amber-800">
            <Sparkles size={12} /> Peak hours
          </span>
        )}
      </div>
      <dl className="mt-3 space-y-2 text-sm">
        <Row label={<span className="flex items-center gap-1.5"><Clock size={14} />{formatTime(quote.startTime)} – {formatTime(quote.endTime)}</span>} value={`${quote.hours} h × ${formatSAR(quote.hourlyRate)}`} />
        <Row label="Base price" value={formatSAR(quote.baseAmount)} />
        {quote.peakHour && <Row label="Peak-hour surcharge (25%)" value={`+ ${formatSAR(quote.peakSurcharge)}`} />}
      </dl>
      <div className="mt-3 flex items-end justify-between border-t border-slate-200 pt-3">
        <span className="text-sm font-medium text-slate-700">Total</span>
        <span className="text-2xl font-semibold tracking-tight text-slate-900">{formatSAR(quote.totalPrice)}</span>
      </div>
      <p className="mt-3 flex items-start gap-1.5 text-xs text-slate-500">
        <CalendarClock size={13} className="mt-0.5 shrink-0" />
        <span>Rule: {quote.strategyDescription}. <span className="font-mono text-[11px] text-slate-400">{quote.strategyName}</span></span>
      </p>
    </div>
  )
}

function Row({ label, value }) {
  return (
    <div className="flex items-center justify-between text-slate-600">
      <dt>{label}</dt>
      <dd className="font-medium text-slate-800">{value}</dd>
    </div>
  )
}

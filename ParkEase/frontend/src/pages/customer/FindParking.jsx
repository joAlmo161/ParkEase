import { useState } from 'react'
import { ChevronRight, RefreshCw, SearchX } from 'lucide-react'
import { spotsApi } from '../../api/parkease'
import { useApi } from '../../api/useApi'
import { PARKING_TYPES, SPOT_STATUSES } from '../../constants'
import { Button, Card, EmptyState, ErrorBanner, PageHeader, Select, Spinner, StatusBadge, TypeIcon } from '../../components/ui'
import { formatSAR } from '../../utils/format'
import { BookingModal } from './BookingModal'

const PRICE_OPTIONS = [
  { value: '', label: 'Any price' },
  { value: '10', label: 'Up to 10 SAR/h' },
  { value: '15', label: 'Up to 15 SAR/h' },
  { value: '20', label: 'Up to 20 SAR/h' },
]

export function FindParking({ refreshKey, onChanged, onNavigate }) {
  const [type, setType] = useState('')
  const [status, setStatus] = useState('AVAILABLE')
  const [maxPrice, setMaxPrice] = useState('')
  const [selected, setSelected] = useState(null)

  // Filtering is done by the Java backend (query parameters).
  const { data: spots, loading, error, reload } = useApi(
    () => spotsApi.list({ type, status, maxPrice }),
    [type, status, maxPrice, refreshKey],
  )

  const resetFilters = () => { setType(''); setStatus(''); setMaxPrice('') }

  return (
    <>
      <PageHeader
        title="Find parking"
        subtitle="Pick a spot to see its details and the exact price before you book."
        actions={<Button variant="secondary" icon={RefreshCw} onClick={reload}>Refresh</Button>}
      />

      <Card className="mb-6 p-4">
        <div className="grid gap-3 sm:grid-cols-3">
          <Select aria-label="Parking type" value={type} onChange={setType}
            options={[{ value: '', label: 'All types' }, ...PARKING_TYPES]} />
          <Select aria-label="Status" value={status} onChange={setStatus}
            options={[{ value: '', label: 'All statuses' }, ...SPOT_STATUSES]} />
          <Select aria-label="Maximum hourly price" value={maxPrice} onChange={setMaxPrice} options={PRICE_OPTIONS} />
        </div>
      </Card>

      <ErrorBanner message={error} onRetry={reload} />

      {loading && !spots ? (
        <Spinner label="Loading parking spots…" />
      ) : spots?.length === 0 ? (
        <Card>
          <EmptyState icon={SearchX} title="No spots match your filters" message="Try another type, status or price range."
            action={<Button variant="secondary" onClick={resetFilters}>Clear filters</Button>} />
        </Card>
      ) : (
        <>
          <p className="mb-3 text-sm text-slate-500">{spots?.length} spot{spots?.length === 1 ? '' : 's'} found</p>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {spots?.map((spot) => <SpotCard key={spot.id} spot={spot} onSelect={() => setSelected(spot)} />)}
          </div>
        </>
      )}

      {selected && (
        <BookingModal
          spot={selected}
          onClose={() => setSelected(null)}
          onBooked={() => { setSelected(null); onChanged(); onNavigate('reservations') }}
        />
      )}
    </>
  )
}

function SpotCard({ spot, onSelect }) {
  const available = spot.status === 'AVAILABLE'
  return (
    <Card className={`flex flex-col p-5 ${available ? '' : 'bg-slate-50/50'}`}>
      <div className="flex items-start justify-between">
        <div className="flex items-center gap-3">
          <TypeIcon type={spot.type} />
          <div>
            <p className="text-lg font-semibold leading-tight text-slate-900">{spot.spotNumber}</p>
            <p className="text-xs text-slate-500">{spot.typeLabel}</p>
          </div>
        </div>
        <StatusBadge status={spot.status} label={spot.statusLabel} />
      </div>
      <ul className="mt-4 flex-1 space-y-1 text-xs text-slate-500">
        {spot.features.slice(0, 2).map((f) => <li key={f}>• {f}</li>)}
      </ul>
      <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-4">
        <p className="text-sm">
          <span className="text-lg font-semibold text-slate-900">{formatSAR(spot.hourlyPrice)}</span>
          <span className="text-slate-500"> / hour</span>
        </p>
        <Button size="sm" variant={available ? 'primary' : 'secondary'} onClick={onSelect}>
          {available ? 'Book' : 'Details'} <ChevronRight size={14} />
        </Button>
      </div>
    </Card>
  )
}

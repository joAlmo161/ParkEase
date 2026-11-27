import { ArrowRight, Radio } from 'lucide-react'
import { EmptyState, StatusBadge } from './ui'
import { timeAgo } from '../utils/format'

/** Shows the entries recorded by one of the Java observers. */
export function ActivityFeed({ entries, emptyMessage, limit = 8 }) {
  if (!entries?.length) {
    return <EmptyState icon={Radio} title="No activity yet" message={emptyMessage} />
  }
  return (
    <ul className="divide-y divide-slate-100">
      {entries.slice(0, limit).map((e, i) => (
        <li key={i} className="flex items-center gap-3 px-5 py-3">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-slate-100 text-xs font-semibold text-slate-700">
            {e.spotNumber}
          </div>
          <div className="min-w-0 flex-1">
            <p className="text-sm leading-snug text-slate-800">{e.message}</p>
            <div className="mt-1 flex items-center gap-1.5">
              <StatusBadge status={e.fromStatus} />
              <ArrowRight size={12} className="text-slate-400" />
              <StatusBadge status={e.toStatus} />
            </div>
          </div>
          <span className="shrink-0 text-xs text-slate-400">{timeAgo(e.time)}</span>
        </li>
      ))}
    </ul>
  )
}

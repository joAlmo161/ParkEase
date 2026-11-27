import { useEffect, useRef, useState } from 'react'
import { ArrowLeftRight, Bell, Menu, ShieldCheck, SquareParking, UserRound, X } from 'lucide-react'
import { dashboardApi } from '../api/parkease'
import { timeAgo } from '../utils/format'

export function Layout({ role, navItems, page, onNavigate, onSwitchRole, onExit, refreshKey, children }) {
  const [mobileOpen, setMobileOpen] = useState(false)
  const current = navItems.find((n) => n.id === page)

  const sidebar = (
    <div className="flex h-full flex-col bg-navy text-slate-300">
      <div className="flex h-16 items-center gap-2.5 px-5">
        <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand text-white">
          <SquareParking size={20} />
        </div>
        <div>
          <p className="text-base font-semibold leading-tight text-white">ParkEase</p>
          <p className="text-[11px] leading-tight text-slate-400">Smart Parking</p>
        </div>
      </div>

      <p className="px-5 pb-2 pt-6 text-[11px] font-semibold uppercase tracking-wider text-slate-500">
        {role === 'admin' ? 'Administration' : 'Customer'}
      </p>
      <nav className="flex-1 space-y-1 px-3">
        {navItems.map((item) => {
          const active = item.id === page
          return (
            <button
              key={item.id}
              onClick={() => { onNavigate(item.id); setMobileOpen(false) }}
              className={`flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors ${
                active ? 'bg-white/10 text-white' : 'text-slate-400 hover:bg-white/5 hover:text-white'
              }`}
            >
              <item.icon size={18} className={active ? 'text-cyan' : ''} />
              {item.label}
            </button>
          )
        })}
      </nav>

      <div className="m-3 rounded-xl bg-white/5 p-3">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-full bg-white/10 text-white">
            {role === 'admin' ? <ShieldCheck size={18} /> : <UserRound size={18} />}
          </div>
          <div className="min-w-0">
            <p className="truncate text-sm font-medium text-white">{role === 'admin' ? 'Administrator' : 'Demo Customer'}</p>
            <p className="text-xs text-slate-400">Demo account</p>
          </div>
        </div>
        <button onClick={onExit} className="mt-3 w-full rounded-lg py-1.5 text-xs font-medium text-slate-300 ring-1 ring-white/10 hover:bg-white/10">
          Back to role selection
        </button>
      </div>
    </div>
  )

  return (
    <div className="min-h-screen">
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-64 lg:block">{sidebar}</aside>

      {mobileOpen && (
        <div className="fixed inset-0 z-40 lg:hidden">
          <div className="absolute inset-0 bg-slate-900/50" onClick={() => setMobileOpen(false)} />
          <aside className="relative h-full w-64">{sidebar}</aside>
          <button onClick={() => setMobileOpen(false)} className="absolute left-[17rem] top-4 rounded-lg bg-white p-1.5 text-slate-600" aria-label="Close menu">
            <X size={18} />
          </button>
        </div>
      )}

      <div className="lg:pl-64">
        <header className="sticky top-0 z-20 flex h-16 items-center gap-3 border-b border-slate-200/80 bg-white/90 px-4 backdrop-blur sm:px-6">
          <button onClick={() => setMobileOpen(true)} className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden" aria-label="Open menu">
            <Menu size={20} />
          </button>
          <p className="text-sm font-medium text-slate-500">
            {role === 'admin' ? 'Admin' : 'Customer'} <span className="mx-1 text-slate-300">/</span>
            <span className="text-slate-900">{current?.label}</span>
          </p>
          <div className="ml-auto flex items-center gap-2">
            <RoleSwitch role={role} onSwitch={onSwitchRole} />
            <NotificationBell refreshKey={refreshKey} />
          </div>
        </header>
        <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:py-8">{children}</main>
      </div>
    </div>
  )
}

function RoleSwitch({ role, onSwitch }) {
  return (
    <div className="hidden items-center rounded-lg bg-slate-100 p-1 sm:flex">
      {['customer', 'admin'].map((r) => (
        <button
          key={r}
          onClick={() => onSwitch(r)}
          className={`rounded-md px-3 py-1 text-xs font-medium capitalize transition-colors ${
            role === r ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'
          }`}
        >
          {r}
        </button>
      ))}
      <ArrowLeftRight size={14} className="mx-1.5 text-slate-400" />
    </div>
  )
}

/** Shows notifications produced by the Java NotificationService (fed by NotificationObserver and BookingFacade). */
function NotificationBell({ refreshKey }) {
  const [open, setOpen] = useState(false)
  const [items, setItems] = useState([])
  const [seenId, setSeenId] = useState(0)
  const ref = useRef(null)

  useEffect(() => {
    dashboardApi.activity().then((d) => setItems(d.notifications)).catch(() => {})
  }, [refreshKey, open])

  useEffect(() => {
    const close = (e) => ref.current && !ref.current.contains(e.target) && setOpen(false)
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [])

  const unread = items.filter((n) => n.id > seenId).length

  return (
    <div className="relative" ref={ref}>
      <button
        onClick={() => { setOpen(!open); if (items[0]) setSeenId(items[0].id) }}
        className="relative rounded-lg p-2 text-slate-500 hover:bg-slate-100 hover:text-slate-700"
        aria-label="Notifications"
      >
        <Bell size={20} />
        {unread > 0 && (
          <span className="absolute right-1 top-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-occupied px-1 text-[10px] font-semibold text-white">
            {unread > 9 ? '9+' : unread}
          </span>
        )}
      </button>
      {open && (
        <div className="absolute right-0 mt-2 w-80 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-lg sm:w-96">
          <div className="border-b border-slate-100 px-4 py-3">
            <p className="text-sm font-semibold text-slate-900">Notifications</p>
            <p className="text-xs text-slate-500">Simulated messages sent by the Java NotificationService</p>
          </div>
          <ul className="max-h-96 divide-y divide-slate-100 overflow-y-auto">
            {items.length === 0 && <li className="px-4 py-8 text-center text-sm text-slate-500">No notifications yet</li>}
            {items.slice(0, 20).map((n) => (
              <li key={n.id} className="px-4 py-3">
                <div className="flex items-center justify-between gap-2">
                  <p className="text-sm font-medium text-slate-800">{n.title}</p>
                  <span className="shrink-0 text-[11px] text-slate-400">{timeAgo(n.time)}</span>
                </div>
                <p className="mt-0.5 text-xs text-slate-500">{n.message}</p>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  )
}

import { ArrowRight, CalendarCheck, Car, ShieldCheck, SquareParking, Wrench } from 'lucide-react'

export function RoleSelect({ onSelect }) {
  return (
    <div className="flex min-h-screen flex-col bg-canvas">
      <div className="relative overflow-hidden bg-navy pb-40 pt-14">
        <div className="absolute inset-0 opacity-[0.07]" style={{
          backgroundImage: 'linear-gradient(#fff 1px, transparent 1px), linear-gradient(90deg, #fff 1px, transparent 1px)',
          backgroundSize: '48px 48px',
        }} />
        <div className="relative mx-auto max-w-4xl px-6 text-center">
          <div className="mx-auto mb-6 flex h-14 w-14 items-center justify-center rounded-2xl bg-brand text-white shadow-lg shadow-brand/30">
            <SquareParking size={30} />
          </div>
          <h1 className="text-3xl font-semibold tracking-tight text-white sm:text-4xl">Welcome to ParkEase</h1>
          <p className="mx-auto mt-3 max-w-xl text-base text-slate-300">
            Find, reserve and manage parking spots in one place. Choose how you want to continue.
          </p>
        </div>
      </div>

      <div className="relative mx-auto -mt-28 grid w-full max-w-4xl gap-5 px-6 sm:grid-cols-2">
        <RoleCard
          icon={Car}
          accent="bg-blue-50 text-brand"
          title="Continue as Customer"
          description="Browse available spots, see the price before you book, and manage your reservations."
          points={['Filter by type, status and price', 'Instant price breakdown', 'Cancel active bookings']}
          onClick={() => onSelect('customer')}
        />
        <RoleCard
          icon={ShieldCheck}
          accent="bg-cyan-50 text-cyan-600"
          title="Continue as Admin"
          description="Monitor occupancy, manage parking spots and handle arrivals and completed stays."
          points={['Live parking statistics', 'Add, edit and delete spots', 'Status changes and maintenance']}
          onClick={() => onSelect('admin')}
        />
      </div>

      <div className="mx-auto mt-10 flex max-w-4xl flex-wrap items-center justify-center gap-x-6 gap-y-2 px-6 pb-10 text-xs text-slate-500">
        <span className="flex items-center gap-1.5"><CalendarCheck size={14} /> Demo mode, no sign-in needed</span>
        <span className="flex items-center gap-1.5"><Wrench size={14} /> Data resets when the server restarts</span>
      </div>
    </div>
  )
}

function RoleCard({ icon: Icon, accent, title, description, points, onClick }) {
  return (
    <button
      onClick={onClick}
      className="group flex flex-col rounded-2xl border border-slate-200 bg-white p-6 text-left shadow-sm transition-shadow hover:shadow-md focus:outline-none focus-visible:ring-2 focus-visible:ring-brand"
    >
      <div className={`mb-5 flex h-12 w-12 items-center justify-center rounded-xl ${accent}`}>
        <Icon size={24} />
      </div>
      <h2 className="text-lg font-semibold text-slate-900">{title}</h2>
      <p className="mt-1.5 text-sm text-slate-500">{description}</p>
      <ul className="mt-4 space-y-1.5 text-sm text-slate-600">
        {points.map((p) => (
          <li key={p} className="flex items-center gap-2">
            <span className="h-1.5 w-1.5 rounded-full bg-cyan" /> {p}
          </li>
        ))}
      </ul>
      <span className="mt-6 inline-flex items-center gap-1.5 text-sm font-semibold text-brand">
        Get started <ArrowRight size={16} className="transition-transform group-hover:translate-x-0.5" />
      </span>
    </button>
  )
}

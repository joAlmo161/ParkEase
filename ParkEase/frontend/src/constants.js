import { Accessibility, Car, Crown, Zap } from 'lucide-react'

// Display settings only (labels, colours, icons). All rules live in the Java backend.

export const PARKING_TYPES = [
  { value: 'REGULAR', label: 'Regular', icon: Car, tint: 'bg-blue-50 text-brand' },
  { value: 'VIP', label: 'VIP', icon: Crown, tint: 'bg-violet-50 text-violet-600' },
  { value: 'EV', label: 'Electric Vehicle', icon: Zap, tint: 'bg-cyan-50 text-cyan-600' },
  { value: 'ACCESSIBLE', label: 'Accessible', icon: Accessibility, tint: 'bg-indigo-50 text-indigo-600' },
]

export const SPOT_STATUSES = [
  { value: 'AVAILABLE', label: 'Available', dot: 'bg-available', badge: 'bg-green-50 text-green-700 ring-green-600/20' },
  { value: 'RESERVED', label: 'Reserved', dot: 'bg-reserved', badge: 'bg-amber-50 text-amber-700 ring-amber-600/20' },
  { value: 'OCCUPIED', label: 'Occupied', dot: 'bg-occupied', badge: 'bg-red-50 text-red-700 ring-red-600/20' },
  { value: 'MAINTENANCE', label: 'Maintenance', dot: 'bg-maintenance', badge: 'bg-slate-100 text-slate-600 ring-slate-500/20' },
]

export const RESERVATION_STATUSES = {
  ACTIVE: { label: 'Reserved', badge: 'bg-amber-50 text-amber-700 ring-amber-600/20' },
  CHECKED_IN: { label: 'Checked in', badge: 'bg-blue-50 text-blue-700 ring-blue-600/20' },
  COMPLETED: { label: 'Completed', badge: 'bg-green-50 text-green-700 ring-green-600/20' },
  CANCELLED: { label: 'Cancelled', badge: 'bg-slate-100 text-slate-600 ring-slate-500/20' },
}

export const typeInfo = (value) => PARKING_TYPES.find((t) => t.value === value) ?? PARKING_TYPES[0]
export const statusInfo = (value) => SPOT_STATUSES.find((s) => s.value === value) ?? SPOT_STATUSES[0]

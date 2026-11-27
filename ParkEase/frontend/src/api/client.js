import axios from 'axios'

// Vite forwards /api to the Java backend (see vite.config.js).
export const http = axios.create({ baseURL: '/api', timeout: 10000 })

/** Turns any Axios error into a sentence we can show to the user. */
export function getErrorMessage(error) {
  if (error?.response?.data?.message) return error.response.data.message
  if (error?.code === 'ECONNABORTED') return 'The server took too long to respond. Please try again.'
  // No response at all, or the Vite proxy's empty 5xx when the backend is not running.
  if (!error?.response || error.response.status >= 500) {
    return 'Cannot reach the ParkEase server. Make sure the Java backend is running on port 8080.'
  }
  return 'Something went wrong. Please try again.'
}

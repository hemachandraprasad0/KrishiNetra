import { Crop, DashboardStats, Detection, LocationSuggestion, User, WeatherData } from '../types';

const BASE = ''; // proxied by Vite to backend

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const userRaw = localStorage.getItem('kn_user');
  const user = userRaw ? JSON.parse(userRaw) : null;
  const headers: Record<string, string> = { ...(options.headers as Record<string, string> || {}) };
  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = headers['Content-Type'] || 'application/json';
  }
  if (user?.id) headers['X-User-Id'] = String(user.id);

  const res = await fetch(`${BASE}${path}`, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (!res.ok || data.success === false) {
    throw new Error(data.message || `Request failed (${res.status})`);
  }
  return data.data as T;
}

export const api = {
  register(payload: any) {
    return request<User>('/api/auth/register', { method: 'POST', body: JSON.stringify(payload) });
  },
  login(payload: { email: string; password: string }) {
    return request<User>('/api/auth/login', { method: 'POST', body: JSON.stringify(payload) });
  },
  me() {
    return request<User>('/api/auth/me');
  },
  updateProfile(payload: any) {
    return request<User>('/api/auth/profile', { method: 'PUT', body: JSON.stringify(payload) });
  },
  getCrops() {
    return request<Crop[]>('/api/crops');
  },
  detect(formData: FormData) {
    return request<Detection>('/api/detections', { method: 'POST', body: formData });
  },
  getHistory() {
    return request<Detection[]>('/api/detections');
  },
  getDetection(id: number) {
    return request<Detection>(`/api/detections/${id}`);
  },
  deleteDetection(id: number) {
    return request<null>(`/api/detections/${id}`, { method: 'DELETE' });
  },
  getStats() {
    return request<DashboardStats>('/api/detections/stats');
  },
  getWeather(location: string) {
    return request<WeatherData>(`/api/weather?location=${encodeURIComponent(location)}`);
  },
  getWeatherByCoords(lat: number, lon: number) {
    return request<WeatherData>(`/api/weather/coords?lat=${encodeURIComponent(lat)}&lon=${encodeURIComponent(lon)}`);
  },
  searchLocations(query: string) {
    return request<LocationSuggestion[]>(`/api/weather/suggest?q=${encodeURIComponent(query)}`);
  },
  health() {
    return request<any>('/api/health');
  }
};

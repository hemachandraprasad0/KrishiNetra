export type Role = 'FARMER' | 'ADMIN';

export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
  language: string;
  displayName?: string;
  dashboardTitle?: string;
  phone?: string;
  location?: string;
  farmSize?: number | null;
  soilType?: string;
}

export interface Crop {
  id: number;
  cropCode: string;
  nameEn: string;
  nameKn: string;
  season: string;
  descriptionEn: string;
  descriptionKn: string;
  imageUrl: string;
}

export interface Recommendation {
  id?: number;
  titleEn: string;
  titleKn: string;
  descriptionEn: string;
  descriptionKn: string;
  severity: 'LOW' | 'MEDIUM' | 'HIGH' | 'INFO';
}

export interface Detection {
  id: number;
  farmerId: number;
  cropId?: number | null;
  cropCode: string;
  cropNameEn: string;
  cropNameKn: string;
  imageUrl: string;
  predictedLabel: string;
  diseaseName: string;
  diseaseDisplay: string;
  confidence: number;
  confidencePercent: number;
  isHealthy: boolean;
  modelName: string;
  modelVersion: string;
  status: string;
  notes?: string;
  createdAt: string;
  recommendations: Recommendation[];
}

export interface DashboardStats {
  totalDetections: number;
  healthyCount: number;
  diseasedCount: number;
  averageConfidence: number;
  recentDetections: Detection[];
}

export interface LocationSuggestion {
  name: string;
  admin1?: string;
  country?: string;
  latitude: number;
  longitude: number;
  label: string;
}

export interface WeatherData {
  location: string;
  admin1?: string;
  country?: string;
  latitude: number;
  longitude: number;
  current: {
    temperature_2m?: number;
    relative_humidity_2m?: number;
    precipitation?: number;
    weather_code?: number;
    wind_speed_10m?: number;
  };
  daily: Array<{
    date: string;
    tempMax: number;
    tempMin: number;
    precipitation: number;
    weatherCode: number;
    weatherText: string;
  }>;
  risks: Array<{
    titleEn: string;
    titleKn: string;
    severity: string;
    descriptionEn: string;
    descriptionKn: string;
  }>;
}

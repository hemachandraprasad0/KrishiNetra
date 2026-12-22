package com.krishinetra.service;

import com.krishinetra.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

/**
 * WeatherService uses Open-Meteo (free, no API key).
 * Also computes simple rule-based environmental risk indicators (not fabricated sensor data).
 */
@Service
public class WeatherService {
    private final RestTemplate restTemplate;
    private final String weatherBaseUrl;
    private final String geocodingBaseUrl;

    public WeatherService(RestTemplate restTemplate,
                          @Value("${weather.api.base-url}") String weatherBaseUrl,
                          @Value("${weather.geocoding.base-url}") String geocodingBaseUrl) {
        this.restTemplate = restTemplate;
        this.weatherBaseUrl = weatherBaseUrl;
        this.geocodingBaseUrl = geocodingBaseUrl;
    }

    public Map<String, Object> getWeatherByLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new ValidationException("Location is required.");
        }
        Map<String, Object> geo = geocode(location);
        double lat = ((Number) geo.get("latitude")).doubleValue();
        double lon = ((Number) geo.get("longitude")).doubleValue();
        String resolvedName = String.valueOf(geo.getOrDefault("name", location));
        String country = String.valueOf(geo.getOrDefault("country", ""));
        String admin1 = String.valueOf(geo.getOrDefault("admin1", ""));
        return buildWeatherResponse(resolvedName, admin1, country, lat, lon);
    }

    public Map<String, Object> getWeatherByCoordinates(double lat, double lon) {
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new ValidationException("Invalid coordinates.");
        }
        return buildWeatherResponse("Current location", "", "", lat, lon);
    }

    /**
     * Place-name suggestions for the weather search box (similar to a maps autocomplete).
     * Uses Open-Meteo geocoding; no results are invented locally.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> searchLocations(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        String url = UriComponentsBuilder.fromHttpUrl(geocodingBaseUrl)
                .queryParam("name", query.trim())
                .queryParam("count", 8)
                .queryParam("language", "en")
                .queryParam("format", "json")
                .toUriString();
        try {
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
            if (resp == null) return Collections.emptyList();
            List<Map<String, Object>> results = (List<Map<String, Object>>) resp.get("results");
            if (results == null) return Collections.emptyList();

            List<Map<String, Object>> out = new ArrayList<>();
            for (Map<String, Object> result : results) {
                String name = String.valueOf(result.getOrDefault("name", ""));
                if (name.isBlank()) continue;
                String admin1 = String.valueOf(result.getOrDefault("admin1", ""));
                String country = String.valueOf(result.getOrDefault("country", ""));
                List<String> parts = new ArrayList<>();
                parts.add(name);
                if (!admin1.isBlank() && !admin1.equals("null")) parts.add(admin1);
                if (!country.isBlank() && !country.equals("null")) parts.add(country);

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", name);
                item.put("admin1", admin1.equals("null") ? "" : admin1);
                item.put("country", country.equals("null") ? "" : country);
                item.put("latitude", result.get("latitude"));
                item.put("longitude", result.get("longitude"));
                item.put("label", String.join(", ", parts));
                out.add(item);
            }
            return out;
        } catch (RestClientException e) {
            throw new ValidationException("Place suggestions are temporarily unavailable. Please check your internet connection and try again.");
        }
    }

    private Map<String, Object> buildWeatherResponse(String resolvedName, String admin1, String country, double lat, double lon) {
        Map<String, Object> weather = fetchForecast(lat, lon);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("location", resolvedName);
        out.put("admin1", admin1);
        out.put("country", country);
        out.put("latitude", lat);
        out.put("longitude", lon);
        out.putAll(weather);
        out.put("risks", computeRisks(weather));
        return out;
    }

    private Map<String, Object> geocode(String location) {
        String url = UriComponentsBuilder.fromHttpUrl(geocodingBaseUrl)
                .queryParam("name", location)
                .queryParam("count", 1)
                .queryParam("language", "en")
                .queryParam("format", "json")
                .toUriString();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
            if (resp == null || !resp.containsKey("results")) {
                throw new ValidationException("Could not find location: " + location);
            }
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) resp.get("results");
            if (results == null || results.isEmpty()) {
                throw new ValidationException("Could not find location: " + location);
            }
            return results.get(0);
        } catch (ValidationException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ValidationException("Weather service is temporarily unavailable. Please check your internet connection and try again.");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchForecast(double lat, double lon) {
        String url = UriComponentsBuilder.fromHttpUrl(weatherBaseUrl)
                .queryParam("latitude", lat)
                .queryParam("longitude", lon)
                .queryParam("current", "temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m")
                .queryParam("daily", "temperature_2m_max,temperature_2m_min,precipitation_sum,weather_code")
                .queryParam("timezone", "auto")
                .queryParam("forecast_days", 5)
                .toUriString();
        try {
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
            if (resp == null) throw new ValidationException("Weather data unavailable.");

            Map<String, Object> out = new LinkedHashMap<>();
            Map<String, Object> current = (Map<String, Object>) resp.getOrDefault("current", Collections.emptyMap());
            out.put("current", current);

            // Build simple daily forecast list
            Map<String, Object> daily = (Map<String, Object>) resp.getOrDefault("daily", Collections.emptyMap());
            List<String> times = (List<String>) daily.getOrDefault("time", Collections.emptyList());
            List<?> tmax = (List<?>) daily.getOrDefault("temperature_2m_max", Collections.emptyList());
            List<?> tmin = (List<?>) daily.getOrDefault("temperature_2m_min", Collections.emptyList());
            List<?> precip = (List<?>) daily.getOrDefault("precipitation_sum", Collections.emptyList());
            List<?> codes = (List<?>) daily.getOrDefault("weather_code", Collections.emptyList());

            List<Map<String, Object>> days = new ArrayList<>();
            for (int i = 0; i < times.size(); i++) {
                Map<String, Object> d = new LinkedHashMap<>();
                d.put("date", times.get(i));
                d.put("tempMax", i < tmax.size() ? tmax.get(i) : null);
                d.put("tempMin", i < tmin.size() ? tmin.get(i) : null);
                d.put("precipitation", i < precip.size() ? precip.get(i) : null);
                int code = i < codes.size() && codes.get(i) instanceof Number ? ((Number) codes.get(i)).intValue() : -1;
                d.put("weatherCode", code);
                d.put("weatherText", weatherText(code));
                days.add(d);
            }
            out.put("daily", days);
            return out;
        } catch (ValidationException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ValidationException("Weather service is temporarily unavailable. Please check your internet connection and try again.");
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> computeRisks(Map<String, Object> weather) {
        List<Map<String, Object>> risks = new ArrayList<>();
        Map<String, Object> current = (Map<String, Object>) weather.getOrDefault("current", Collections.emptyMap());
        double humidity = toDouble(current.get("relative_humidity_2m"));
        double temp = toDouble(current.get("temperature_2m"));
        double precip = toDouble(current.get("precipitation"));

        if (humidity >= 85) {
            risks.add(risk("High humidity", "ಹೆಚ್ಚಿನ ಆರ್ದ್ರತೆ", "HIGH",
                    "Humidity is high (" + humidity + "%). Fungal diseases can spread faster. Inspect leaves and improve airflow.",
                    "ಆರ್ದ್ರತೆ ಹೆಚ್ಚಾಗಿದೆ (" + humidity + "%). ಶಿಲೀಂಧ್ರ ರೋಗಗಳು ವೇಗವಾಗಿ ಹರಡಬಹುದು. ಎಲೆಗಳನ್ನು ಪರಿಶೀಲಿಸಿ ಮತ್ತು ಗಾಳಿಯ ಸಂಚಾರ ಸುಧಾರಿಸಿ."));
        } else if (humidity >= 70) {
            risks.add(risk("Moderate humidity", "ಮಧ್ಯಮ ಆರ್ದ್ರತೆ", "MEDIUM",
                    "Humidity is moderate (" + humidity + "%). Monitor crops for early disease signs.",
                    "ಆರ್ದ್ರತೆ ಮಧ್ಯಮವಾಗಿದೆ (" + humidity + "%). ಆರಂಭಿಕ ರೋಗ ಚಿಹ್ನೆಗಳಿಗಾಗಿ ಬೆಳೆಗಳನ್ನು ಗಮನಿಸಿ."));
        } else {
            risks.add(risk("Low humidity", "ಕಡಿಮೆ ಆರ್ದ್ರತೆ", "LOW",
                    "Humidity is low (" + humidity + "%). Fungal risk is generally lower, but watch for water stress.",
                    "ಆರ್ದ್ರತೆ ಕಡಿಮೆಯಾಗಿದೆ (" + humidity + "%). ಶಿಲೀಂಧ್ರ ಅಪಾಯ ಸಾಮಾನ್ಯವಾಗಿ ಕಡಿಮೆ, ಆದರೆ ನೀರಿನ ಒತ್ತಡವನ್ನು ಗಮನಿಸಿ."));
        }

        if (temp >= 35) {
            risks.add(risk("Heat stress", "ಉಷ್ಣ ಒತ್ತಡ", "HIGH",
                    "Temperature is high (" + temp + "\u00B0C). Ensure adequate irrigation and avoid midday spraying.",
                    "ತಾಪಮಾನ ಹೆಚ್ಚಾಗಿದೆ (" + temp + "\u00B0C). ಸಾಕಷ್ಟು ನೀರಾವರಿ ಖಚಿತಪಡಿಸಿ ಮತ್ತು ಮಧ್ಯಾಹ್ನ ಸಿಂಪಡಣೆ ತಪ್ಪಿಸಿ."));
        } else if (temp <= 10) {
            risks.add(risk("Cold stress", "ಶೀತ ಒತ್ತಡ", "MEDIUM",
                    "Temperature is low (" + temp + "\u00B0C). Protect sensitive crops from cold stress.",
                    "ತಾಪಮಾನ ಕಡಿಮೆಯಾಗಿದೆ (" + temp + "\u00B0C). ಸಂವೇದನಾಶೀಲ ಬೆಳೆಗಳನ್ನು ಶೀತದಿಂದ ರಕ್ಷಿಸಿ."));
        } else {
            risks.add(risk("Favorable temperature", "ಅನುಕೂಲಕರ ತಾಪಮಾನ", "LOW",
                    "Temperature (" + temp + "\u00B0C) is generally favorable for most crops.",
                    "ತಾಪಮಾನ (" + temp + "\u00B0C) ಬಹುತೇಕ ಬೆಳೆಗಳಿಗೆ ಅನುಕೂಲಕರವಾಗಿದೆ."));
        }

        if (precip > 5) {
            risks.add(risk("Heavy rain risk", "ಭಾರಿ ಮಳೆ ಅಪಾಯ", "MEDIUM",
                    "Recent precipitation is " + precip + " mm. Check drainage and watch for waterlogging.",
                    "ಇತ್ತೀಚಿನ ಮಳೆ " + precip + " ಮಿ.ಮೀ. ನೀರು ಹರಿವು ಪರಿಶೀಲಿಸಿ ಮತ್ತು ನೀರು ನಿಲ್ಲುವಿಕೆಯನ್ನು ಗಮನಿಸಿ."));
        }
        return risks;
    }

    private Map<String, Object> risk(String titleEn, String titleKn, String severity, String descEn, String descKn) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("titleEn", titleEn);
        m.put("titleKn", titleKn);
        m.put("severity", severity);
        m.put("descriptionEn", descEn);
        m.put("descriptionKn", descKn);
        return m;
    }

    private double toDouble(Object v) {
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return v == null ? 0.0 : Double.parseDouble(v.toString()); } catch (Exception e) { return 0.0; }
    }

    private String weatherText(int code) {
        // Minimal WMO weather code mapping
        return switch (code) {
            case 0 -> "Clear sky";
            case 1, 2, 3 -> "Partly cloudy";
            case 45, 48 -> "Fog";
            case 51, 53, 55, 56, 57 -> "Drizzle";
            case 61, 63, 65, 66, 67 -> "Rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 95, 96, 99 -> "Thunderstorm";
            default -> "Unknown";
        };
    }
}

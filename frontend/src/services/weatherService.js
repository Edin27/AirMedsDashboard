import { fetchWeatherApi } from "openmeteo";

// Edinburgh bounding box
const EDINBURGH_BOUNDS = {
    north: 55.975,
    south: 55.915,
    west: -3.245,
    east: -3.110
};

class WeatherService {
    constructor() {
        // Cache storage
        this.gridCache = {
            data: null,
            timestamp: null,
            ttl: 10 * 60 * 1000 // 10 minutes
        };

        this.droneCache = {
            data: null,
            timestamp: null,
            ttl: 10 * 60 * 1000 // 10 minutes
        };
    }

    // Check if cache is still valid
    isCacheValid(cache) {
        if (!cache.data || !cache.timestamp) return false;
        return Date.now() - cache.timestamp < cache.ttl;
    }

    // Build a coarse grid over Edinburgh only
    buildGrid() {
        const pts = [];
        const step = 0.015; // ~1.5 km grid

        for (let lat = EDINBURGH_BOUNDS.south; lat <= EDINBURGH_BOUNDS.north; lat += step) {
            for (let lng = EDINBURGH_BOUNDS.west; lng <= EDINBURGH_BOUNDS.east; lng += step) {
                pts.push({ lat, lng });
            }
        }
        return pts;
    }

    /**
     * Fetch weather for Edinburgh grid (with caching)
     */
    async getWeatherGrid() {
        // Return cached data if valid
        if (this.isCacheValid(this.gridCache)) {
            console.log('Using cached grid weather data');
            return this.gridCache.data;
        }

        const points = this.buildGrid();
        if (points.length === 0) return [];

        const url = "https://api.open-meteo.com/v1/forecast";

        // Build batch params
        const params = {
            latitude: points.map(p => p.lat),
            longitude: points.map(p => p.lng),
            current: ["precipitation", "wind_speed_10m", "temperature_2m"],
            wind_speed_unit: "mph",
            precipitation_unit: "mm",
            temperature_unit: "celsius"
        };

        try {
            console.log('Fetching fresh grid weather data from API');
            const responses = await fetchWeatherApi(url, params);

            const weatherData = points.map((cell, i) => {
                const res = responses[i];
                const curr = res.current();
                const offset = res.utcOffsetSeconds();

                return {
                    lat: cell.lat,
                    lng: cell.lng,
                    time: new Date((Number(curr.time()) + offset) * 1000),
                    precipitation: curr.variables(0).value(),
                    windSpeed: curr.variables(1).value(),
                    temperature: curr.variables(2).value()
                };
            });

            // Update cache
            this.gridCache.data = weatherData;
            this.gridCache.timestamp = Date.now();

            return weatherData;
        } catch (err) {
            console.error("Grid weather error:", err);
            // Return cached data even if expired, better than nothing
            return this.gridCache.data || [];
        }
    }

    /**
     * Fetch weather for multiple drones in 1 request
     */
    async getWeatherForDrones(dronePositions) {
        // Return cached data if valid
        if (this.isCacheValid(this.droneCache)) {
            console.log('Using cached drone weather data');
            return this.droneCache.data;
        }

        if (!dronePositions?.length) return [];

        const url = "https://api.open-meteo.com/v1/forecast";

        const params = {
            latitude: dronePositions.map(p => p.lat),
            longitude: dronePositions.map(p => p.lng),
            current: ["precipitation", "wind_speed_10m"],
            wind_speed_unit: "mph",
            precipitation_unit: "mm",
            temperature_unit: "celsius"
        };

        try {
            console.log('Fetching fresh drone weather data from API');
            const responses = await fetchWeatherApi(url, params);

            const weatherData = dronePositions.map((pos, i) => {
                const res = responses[i];
                const curr = res.current();
                const offset = res.utcOffsetSeconds();

                return {
                    droneId: pos.droneId,
                    lat: pos.lat,
                    lng: pos.lng,
                    time: new Date((Number(curr.time()) + offset) * 1000),
                    rain: curr.variables(0).value(),
                    wind: curr.variables(1).value()
                };
            });

            // Update cache
            this.droneCache.data = weatherData;
            this.droneCache.timestamp = Date.now();

            return weatherData;
        } catch (err) {
            console.error("Drone batch weather error:", err);
            // Return cached data even if expired
            return this.droneCache.data || [];
        }
    }

    // Manual cache clear
    clearCache() {
        this.gridCache = { data: null, timestamp: null, ttl: this.gridCache.ttl };
        this.droneCache = { data: null, timestamp: null, ttl: this.droneCache.ttl };
    }
}

export default new WeatherService();
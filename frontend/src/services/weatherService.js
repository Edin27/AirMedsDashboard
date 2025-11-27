import { fetchWeatherApi } from "openmeteo";

// Fixed Edinburgh bounding box
const EDINBURGH_BOUNDS = {
    north: 55.975,
    south: 55.915,
    west: -3.245,
    east: -3.110
};

class WeatherService {

    // Build a coarse grid over Edinburgh only
    buildGrid() {
        const pts = [];
        const step = 0.02; // ~2 km grid


        for (let lat = EDINBURGH_BOUNDS.south; lat <= EDINBURGH_BOUNDS.north; lat += step) {
            for (let lng = EDINBURGH_BOUNDS.west; lng <= EDINBURGH_BOUNDS.east; lng += step) {
                pts.push({ lat, lng });
            }
        }
        return pts;
    }

    /**
     * Fetch weather for Edinburgh grid
     */
    async getWeatherGrid() {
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
            const responses = await fetchWeatherApi(url, params);

            return points.map((cell, i) => {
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
        } catch (err) {
            console.error("Grid weather error:", err);
            return [];
        }
    }

    /**
     * Fetch weather for multiple drones in ONE request
     */
    async getWeatherForDrones(dronePositions) {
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
            const responses = await fetchWeatherApi(url, params);

            return dronePositions.map((pos, i) => {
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
        } catch (err) {
            console.error("Drone batch weather error:", err);
            return [];
        }
    }
}

export default new WeatherService();


import axios from 'axios';
import { WEATHER_CONFIG } from '../utils/constants';

/**
 * Weather Service
 * Extension point for weather overlay feature
 */
class WeatherService {


    /**
     * Mock weather data for development/testing
     */
    getMockWeatherData(lat, lon) {
        return {
            temperature: 12,
            windSpeed: 8.5,
            windDirection: 225, // SW
            precipitation: 2.5,
            visibility: 10000,
            conditions: 'Clouds',
            description: 'scattered clouds',
            timestamp: new Date()
        };
    }

    /**
     * Mock weather grid for overlay development
     */
    getMockWeatherGrid() {
        // Generate sample grid data
        const grid = [];
        for (let lat = 55.92; lat < 55.97; lat += 0.01) {
            for (let lng = -3.22; lng < -3.16; lng += 0.01) {
                grid.push({
                    lat,
                    lng,
                    windSpeed: Math.random() * 15,
                    precipitation: Math.random() * 10,
                    temperature: 10 + Math.random() * 10
                });
            }
        }
        return grid;
    }
}

export default new WeatherService();

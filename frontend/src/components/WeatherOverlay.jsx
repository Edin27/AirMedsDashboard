import React, { useEffect, useState } from 'react';
import { Rectangle, Popup } from 'react-leaflet';
import weatherService from '../services/weatherService';
import {WEATHER_CONFIG} from "../utils/constants";

/**
 * WeatherOverlay
 * Placeholder for weather visualisation
 */
const WeatherOverlay = ({ bounds, enabled = false }) => {
    const [weatherGrid, setWeatherGrid] = useState([]);

    useEffect(() => {
        if (!enabled) return;

        // Fetch weather data
        const fetchWeather = async () => {
            const grid = await weatherService.getWeatherGrid();
            setWeatherGrid(grid);
        };

        fetchWeather();


        const interval = setInterval(fetchWeather, WEATHER_CONFIG.refreshInterval);
        return () => clearInterval(interval);
    }, [bounds, enabled]);

    if (!enabled) {
        return null;
    }

    return (
        <>
            {weatherGrid.map((cell, index) => {
                const cellColor = getWeatherColor(cell);
                const GRID_STEP = 0.015;
                const half = GRID_STEP / 2;

                const cellBounds = [
                    [cell.lat - half, cell.lng - half],
                    [cell.lat + half, cell.lng + half]
                ];

                return (
                    <Rectangle
                        key={`weather-${index}`}
                        bounds={cellBounds}
                        pathOptions={{
                            fillColor: cellColor,
                            fillOpacity: 0.3,
                            color: cellColor,
                            weight: 1,
                            opacity: 0.5
                        }}
                    >
                        <Popup>
                            <div style={{ minWidth: '120px' }}>
                                <h4 style={{ margin: '0 0 8px 0' }}>Weather Data</h4>
                                <p style={{ margin: '4px 0' }}>
                                    <strong>Wind:</strong> {cell.windSpeed.toFixed(1)} mph
                                </p>
                                <p style={{ margin: '4px 0' }}>
                                    <strong>Rain:</strong> {cell.precipitation.toFixed(1)} mm
                                </p>
                                <p style={{ margin: '4px 0' }}>
                                    <strong>Temp:</strong> {cell.temperature.toFixed(1)}°C
                                </p>
                            </div>
                        </Popup>
                    </Rectangle>
                );
            })}
        </>
    );
};

/**
 * Get color based on weather severity
 */
function getWeatherColor(cell) {
    // Prioritise most severe condition
    if (cell.windSpeed >= 19) return '#E74C3C'; // Strong wind
    if (cell.precipitation >= 2.5) return '#3498DB'; // Heavy precipitation
    if (cell.windSpeed >= 10 && cell.windSpeed < 19) return '#F39C12'; // Moderate wind
    if (cell.precipitation > 0 && cell.precipitation < 2.5) return '#5DADE9'; // Checks if any rain at all

    return '#95A5A6'; //Normal
}

export default WeatherOverlay;

import React, { useEffect, useState } from 'react';
import { Rectangle, Popup } from 'react-leaflet';
import weatherService from '../services/weatherService';

/**
 * WeatherOverlay
 * Placeholder for weather visualisation
 */
const WeatherOverlay = ({ bounds, enabled = false }) => {

};

/**
 * Get color based on weather severity
 */
function getWeatherColor(cell) {
    // Prioritize most severe condition
    if (cell.windSpeed > 15) return '#E74C3C'; // Red - High wind
    if (cell.precipitation > 10) return '#3498DB'; // Blue - Heavy rain
    if (cell.windSpeed > 10) return '#F39C12'; // Orange - Moderate wind
    if (cell.precipitation > 5) return '#5DADE2'; // Light blue - Moderate rain

    return '#95A5A6'; // Gray - Normal
}

export default WeatherOverlay;

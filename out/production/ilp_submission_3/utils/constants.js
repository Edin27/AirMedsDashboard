// ILP Constants and Configuration

// Edinburgh city center coordinates (default map center)
export const EDINBURGH_CENTER = {
    lat: 55.9445,
    lng: -3.1892
};

export const MAP_CONFIG = {
    defaultZoom: 13,
    maxZoom: 50,
    minZoom: 3,
};

// Drone movement configuration
export const DRONE_CONFIG = {
    animationSpeed: 100, // ms per move step
    hoverDuration: 200, // ms to hover at delivery point
    iconSize: 30,
};

// Flight path visualization
export const PATH_CONFIG = {
    colors: [
        '#FF6B6B',
        '#97D1F0',
        '#B795F5',
        '#FFA07A',
        '#98D8C8',
        '#F7DC6F',
        '#4ECDC4',
        '#FFC4F7',
    ],
    weight: 3,
    opacity: 0.7,
};

// No-fly zones styling
export const RESTRICTED_ZONE_CONFIG = {
    color: '#FF0000',
    fillColor: '#FF0000',
    fillOpacity: 0.2,
    weight: 2,
};

// TODO: Weather overlay configuration
export const WEATHER_CONFIG = {
    apiKey: 'YOUR_OPENWEATHERMAP_API_KEY', // ← Add your API key here
    refreshInterval: 300000, // 5 minutes
    layerOpacity: 0.4,
};

// TODO: Alert thresholds
export const ALERT_THRESHOLDS = {
    highWind: 15, // m/s
    heavyRain: 10, // mm/h
    maxDelayMinutes: 10,
};

// TODO: Prediction configuration
export const PREDICTION_CONFIG = {
    windSlowdownFactor: 0.15, // 15% slower in high wind
    baseSpeed: 0.00015, // degrees per step
};

// Drone status colors
export const STATUS_COLORS = {
    idle: '#95A5A6',
    flying: '#3498DB',
    delivering: '#F39C12',
    returning: '#9B59B6',
    unavailable: '#E74C3C',
};
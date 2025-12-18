// Constants and Configuration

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

// Flight path visualisation
export const PATH_CONFIG = {
    colors: [
        '#FF005D',
        '#27E7F5',
        '#F527F2',
        '#A2FF00',
        '#1A592C',
        '#FFE600',
        '#1700FF',
    ],
    weight: 3,
    opacity: 0.7,
};

// No-fly zones styling
export const RESTRICTED_ZONE_CONFIG = {
    color: '#85082D',
    fillColor: '#85082D',
    fillOpacity: 0.5,
    weight: 2,
};

export const WEATHER_CONFIG = {
    apiKey: 'YOUR_OPENWEATHERMAP_API_KEY', // ← Add your API key here
    refreshInterval: 1200000, // 10 minutes
    layerOpacity: 0.4,
};

export const WEATHER_THRESHOLD= {
    windThresholdMph: 19,
    precipitationThresholdMm: 0
}

// Drone status colors
export const STATUS_COLORS = {
    idle: '#95A5A6',
    flying: '#3498DB',
    delivering: '#F39C12',
    returning: '#CEACF2',
    unavailable: '#E74C3C',
};
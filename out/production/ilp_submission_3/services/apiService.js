// File: src/services/apiService.js
import axios from 'axios';

// Change this line:
const API_BASE_URL = '/api/v1';

/**
 * API Service to communicate with backend
 */
class ApiService {
    /**
     * Calculate delivery path for a list of medical dispatch records
     * POST /api/v1/calcDeliveryPath
     */
    async calculateDeliveryPath(medDispatchRecs) {
        try {
            const response = await axios.post(
                `${API_BASE_URL}/calcDeliveryPath`,
                medDispatchRecs
            );
            return response.data;
        } catch (error) {
            console.error('Error calculating delivery path:', error);
            throw error;
        }
    }

    /**
     * Calculate delivery path as GeoJSON
     * POST /api/v1/calcDeliveryPathAsGeoJson
     */
    async calculateDeliveryPathAsGeoJson(medDispatchRecs) {
        try {
            const response = await axios.post(
                `${API_BASE_URL}/calcDeliveryPathAsGeoJson`,
                medDispatchRecs
            );
            return response.data;
        } catch (error) {
            console.error('Error calculating GeoJSON path:', error);
            throw error;
        }
    }

    /**
     * Query available drones for given dispatch records
     * POST /api/v1/queryAvailableDrones
     */
    async queryAvailableDrones(medDispatchRecs) {
        try {
            const response = await axios.post(
                `${API_BASE_URL}/queryAvailableDrones`,
                medDispatchRecs
            );
            return response.data;
        } catch (error) {
            console.error('Error querying available drones:', error);
            throw error;
        }
    }

    /**
     * Get all drones with cooling capability
     * GET /api/v1/dronesWithCooling/{state}
     */
    async getDronesWithCooling(state = true) {
        try {
            const response = await axios.get(
                `${API_BASE_URL}/dronesWithCooling/${state}`
            );
            return response.data;
        } catch (error) {
            console.error('Error fetching drones with cooling:', error);
            throw error;
        }
    }

    /**
     * Get drone details by ID
     * GET /api/v1/droneDetails/{id}
     */
    async getDroneDetails(droneId) {
        try {
            const response = await axios.get(
                `${API_BASE_URL}/droneDetails/${droneId}`
            );
            return response.data;
        } catch (error) {
            console.error('Error fetching drone details:', error);
            throw error;
        }
    }

    /**
     * Parse and validate MedDispatchRec JSON input
     */
    validateMedDispatchRecs(jsonString) {
        try {
            const data = JSON.parse(jsonString);
            const records = Array.isArray(data) ? data : [data];

            // Validate according to backend DTO structure
            records.forEach((rec, index) => {
                if (!rec.id) {
                    throw new Error(`Record ${index} missing id`);
                }
                if (!rec.requirements || !rec.requirements.capacity) {
                    throw new Error(`Record ${index} missing requirements.capacity`);
                }
                // Date, time, cooling, heating, maxCost are optional
            });

            return records;
        } catch (error) {
            throw new Error(`Invalid JSON: ${error.message}`);
        }
    }
}

export default new ApiService();

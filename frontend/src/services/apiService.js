import axios from 'axios';

const API_BASE_URL = '/api/v1';

/**
 * API Service to communicate with backend
 */
class ApiService {
    /**
     * Calculate delivery path for a list of medical dispatch records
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

    async getAllDrones() {
        try {
            const response = await fetch(`${API_BASE_URL}/drones`);
            return response.json();
        } catch (error) {
            console.error('Error retrieving all drones:', error);
            throw error;
        }
    }

    async getRestrictedAreas() {
        try {
            const response = await fetch(`${API_BASE_URL}/restrictedAreas`);
            return response.json();
        } catch (error) {
            console.error('Error retrieving all restricted areas:', error);
            throw error;
        }
    }


    /**
     * Query available drones for given dispatch records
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
}

export default new ApiService();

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
}

export default new ApiService();

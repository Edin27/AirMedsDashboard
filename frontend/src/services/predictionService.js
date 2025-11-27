import { DRONE_CONFIG, PREDICTION_CONFIG } from '../utils/constants';
import weatherService from './weatherService';

/**
 * Prediction Service
 * Extension point for ETA and availability predictions
 */
class PredictionService {

    /**
     * Calculate estimated time of arrival for a drone
     * TODO: Enhance with weather data
     */
    async calculateETA(flightPath, currentIndex = 0, weatherData = null) {
        const remainingSteps = flightPath.length - currentIndex;
        let baseTimeMs = remainingSteps * DRONE_CONFIG.animationSpeed;

        // TODO: Add weather impact
        if (weatherData) {
            const delayFactor = weatherService.calculateDelayFactor(weatherData);
            baseTimeMs *= delayFactor;
        }

        const etaDate = new Date(Date.now() + baseTimeMs);

        return {
            estimatedArrivalTime: etaDate,
            minutesRemaining: Math.ceil(baseTimeMs / 60000),
            secondsRemaining: Math.ceil(baseTimeMs / 1000),
            remainingSteps,
            weatherImpact: weatherData ? 'moderate' : 'none'
        };
    }

    /**
     * Calculate when a drone will be available for next dispatch
     * FUTURE IMPLEMENTATION
     */
    async calculateDroneAvailability(droneId, currentFlightPath, currentIndex) {
        const eta = await this.calculateETA(currentFlightPath, currentIndex);

        return {
            droneId,
            availableAt: eta.estimatedArrivalTime,
            minutesUntilAvailable: eta.minutesRemaining,
            status: 'in-flight',
            // 🔮 FUTURE: Add battery level, maintenance schedule, etc.
        };
    }

    /**
     * Calculate availability for all active drones
     * TODO: Display in availability panel
     */
    calculateFleetAvailability(activeDrones) {
        const availabilities = activeDrones.map(drone => ({
            droneId: drone.droneId,
            currentStatus: drone.status,
            estimatedAvailable: this.estimateReturnTime(drone),
            canAcceptUrgent: drone.status === 'idle' || drone.progress > 80
        }));

        return availabilities;
    }

    /**
     * Estimate return time based on current progress
     */
    estimateReturnTime(drone) {
        if (drone.status === 'idle') {
            return new Date();
        }

        const remainingProgress = 100 - drone.progress;
        const timeMs = (remainingProgress / 100) * DRONE_CONFIG.animationSpeed * 100;

        return new Date(Date.now() + timeMs);
    }

    /**
     * Calculate delivery time prediction for a batch
     * TODO: Show before dispatching
     */
    async predictBatchDeliveryTime(medDispatchRecs, weatherData = null) {
        // TODO: Calculate total path length
        // TODO: Estimate time considering weather
        // TODO: Return prediction object

        return {
            estimatedTotalTime: 0,
            estimatedCompletionTime: new Date(),
            confidence: 'medium'
        };
    }

    /**
     * TODO: Risk assessment for flight path
     */
    assessFlightRisk(flightPath, weatherData) {
        let riskScore = 0;

        // Check weather hazards along path
        // Check restricted zone proximity
        // Check battery/range concerns

        return {
            score: riskScore,
            level: riskScore < 30 ? 'low' : riskScore < 60 ? 'medium' : 'high',
            factors: []
        };
    }
}

export default new PredictionService();

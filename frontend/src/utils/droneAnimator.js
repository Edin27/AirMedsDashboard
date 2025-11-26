import { DRONE_CONFIG } from './constants';

/**
 * Handle real-time drone movement animation along flight paths
 */
export class DroneAnimator {
    constructor(droneId, flightPath, onPositionUpdate, onComplete) {
        this.droneId = droneId;
        this.flightPath = flightPath; // Array of {lat, lng}
        this.onPositionUpdate = onPositionUpdate;
        this.onComplete = onComplete;

        this.currentIndex = 0;
        this.isHovering = false;
        this.animationInterval = null;
        this.status = 'idle'; // idle, flying, delivering, returning, completed

        // Validate flight path
        if (!flightPath || flightPath.length === 0) {
            console.error(`DroneAnimator: Invalid flight path for drone ${droneId}`);
            throw new Error('Flight path is empty or undefined');
        }

        // Validate all points in flight path
        for (let i = 0; i < flightPath.length; i++) {
            const point = flightPath[i];
            if (!point || typeof point.lat !== 'number' || typeof point.lng !== 'number') {
                console.error(`Invalid point at index ${i}:`, point);
                throw new Error(`Invalid coordinate at index ${i}`);
            }
        }

        console.log(`DroneAnimator created for ${droneId} with ${flightPath.length} points`);
    }

    /**
     * Start the animation
     */
    start() {
        if (this.animationInterval) {
            console.warn(`Animator for ${this.droneId} already running`);
            return; // Already running
        }

        console.log(`Starting animation for ${this.droneId}`);
        this.status = 'flying';
        this.animate();
    }

    /**
     * Animation loop
     */
    animate() {
        this.animationInterval = setInterval(() => {
            try {
                // Check if we've reached the end
                if (this.currentIndex >= this.flightPath.length - 1) {
                    console.log(`Drone ${this.droneId} reached end of path`);
                    this.stop();
                    this.status = 'completed';
                    if (this.onComplete) {
                        this.onComplete(this.droneId);
                    }
                    return;
                }

                const currentPos = this.flightPath[this.currentIndex];
                const nextPos = this.flightPath[this.currentIndex + 1];

                // Validate positions
                if (!currentPos || !nextPos) {
                    console.error(`Invalid position at index ${this.currentIndex}:`, {currentPos, nextPos});
                    this.stop();
                    return;
                }

                // Check if next position is identical (hover/delivery point)
                if (this.isIdenticalPosition(currentPos, nextPos)) {
                    if (!this.isHovering) {
                        // Start hovering
                        console.log(`Drone ${this.droneId} hovering at (${currentPos.lat}, ${currentPos.lng})`);
                        this.isHovering = true;
                        this.status = 'delivering';

                        // Update position (stay at delivery point)
                        this.onPositionUpdate({
                            droneId: this.droneId,
                            position: currentPos,
                            status: this.status,
                            progress: (this.currentIndex / (this.flightPath.length - 1)) * 100
                        });

                        // Wait for hover duration before continuing
                        setTimeout(() => {
                            this.isHovering = false;
                            this.status = 'flying';
                            this.currentIndex++; // Skip the first identical point
                            this.currentIndex++; // Move to next actual position
                            console.log(`Drone ${this.droneId} resuming flight from index ${this.currentIndex}`);
                        }, DRONE_CONFIG.hoverDuration);
                    }
                    return;
                }

                // Normal flight movement
                this.currentIndex++;

                // Determine status based on position in path
                // Simple heuristic: if in last 30% of path, assume returning
                const progressRatio = this.currentIndex / (this.flightPath.length - 1);
                if (progressRatio > 0.7) {
                    this.status = 'returning';
                } else {
                    this.status = 'flying';
                }

                const newPosition = this.flightPath[this.currentIndex];

                // Log every 10th position to avoid spam
                if (this.currentIndex % 10 === 0) {
                    console.log(`Drone ${this.droneId} at index ${this.currentIndex}/${this.flightPath.length-1} (${Math.round(progressRatio * 100)}%)`);
                }

                this.onPositionUpdate({
                    droneId: this.droneId,
                    position: newPosition,
                    status: this.status,
                    progress: progressRatio * 100
                });

            } catch (error) {
                console.error(`Error in animation loop for ${this.droneId}:`, error);
                this.stop();
            }

        }, DRONE_CONFIG.animationSpeed);
    }

    /**
     * Check if two positions are identical (for hover detection)
     */
    isIdenticalPosition(pos1, pos2) {
        if (!pos1 || !pos2) return false;

        const threshold = 0.0000001;
        const latDiff = Math.abs(pos1.lat - pos2.lat);
        const lngDiff = Math.abs(pos1.lng - pos2.lng);

        const isIdentical = latDiff < threshold && lngDiff < threshold;

        if (isIdentical) {
            console.log(`Identical positions detected: (${pos1.lat}, ${pos1.lng})`);
        }

        return isIdentical;
    }

    /**
     * Stop the animation
     */
    stop() {
        if (this.animationInterval) {
            console.log(`Stopping animation for ${this.droneId}`);
            clearInterval(this.animationInterval);
            this.animationInterval = null;
        }
    }

    /**
     * Pause the animation
     */
    pause() {
        console.log(`Pausing animation for ${this.droneId}`);
        this.stop();
    }

    /**
     * Resume the animation
     */
    resume() {
        if (!this.animationInterval) {
            console.log(`Resuming animation for ${this.droneId}`);
            this.animate();
        }
    }

    /**
     * Get current position
     */
    getCurrentPosition() {
        if (this.currentIndex >= 0 && this.currentIndex < this.flightPath.length) {
            return this.flightPath[this.currentIndex];
        }
        return null;
    }

    /**
     * Get remaining path
     */
    getRemainingPath() {
        return this.flightPath.slice(this.currentIndex);
    }

    /**
     * Get animation stats
     */
    getStats() {
        return {
            droneId: this.droneId,
            currentIndex: this.currentIndex,
            totalPoints: this.flightPath.length,
            progress: (this.currentIndex / (this.flightPath.length - 1)) * 100,
            status: this.status,
            isHovering: this.isHovering,
            isRunning: this.animationInterval !== null
        };
    }
}

/**
 * FUTURE: Enhanced animator with speed variations based on weather
 */
export class WeatherAwareDroneAnimator extends DroneAnimator {
    constructor(droneId, flightPath, onPositionUpdate, onComplete, weatherService) {
        super(droneId, flightPath, onPositionUpdate, onComplete);
        this.weatherService = weatherService;
    }
    // TODO: Implement when weather service is ready
}

/**
 * TODO: Calculate estimated time of arrival
 */
export function calculateETA(flightPath, currentIndex, weatherData = null) {
    if (!flightPath || currentIndex >= flightPath.length) {
        return 0;
    }

    const remainingSteps = flightPath.length - currentIndex;
    let baseTime = remainingSteps * DRONE_CONFIG.animationSpeed;

    // TODO: Add weather-based delay calculations
    if (weatherData) {
        // const windDelay = calculateWindDelay(flightPath, weatherData);
        // baseTime += windDelay;
    }

    return baseTime;
}

/**
 * TODO: Calculate drone availability time
 */
export function calculateAvailability(droneId, flightPath, currentIndex) {
    const eta = calculateETA(flightPath, currentIndex);
    const availableAt = new Date(Date.now() + eta);

    return {
        droneId,
        estimatedReturnTime: availableAt,
        minutesUntilAvailable: Math.ceil(eta / 60000)
    };
}
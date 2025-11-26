import { DRONE_CONFIG } from './constants';

/**
 * Handle real-time drone movement animation along flight paths
 */
export class DroneAnimator {
    constructor(droneId, flightPath, onPositionUpdate, onComplete) {
        this.droneId = droneId;
        this.flightPath = flightPath;
        this.onPositionUpdate = onPositionUpdate;

        this.onComplete = onComplete;
        this.currentIndex = 0;
        this.interval = null;
        this.status = 'idle';
        this.isHovering = false;
    }




    /**
     * Start the animation
     */
    /**
     * Start the animation with smart status detection
     */
    start() {
        if (!this.flightPath || this.flightPath.length === 0) return;

        // Initialize
        this.currentIndex = 0;
        this.status = 'flying';
        this.isHovering = false;

        // Send initial position
        this.onPositionUpdate({
            droneId: this.droneId,
            position: this.flightPath[0],
            status: "flying",
            progress: 0
        });

        this.interval = setInterval(() => {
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

                //Check if next position is identical (hover/delivery point)
                if (this.isIdenticalPosition(currentPos, nextPos)) {
                    if (!this.isHovering) {
                        // Start hovering
                        console.log(`Drone ${this.droneId} hovering/delivering at (${currentPos.lat}, ${currentPos.lng})`);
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
                const progressRatio = this.currentIndex / (this.flightPath.length - 1);

                const newPosition = this.flightPath[this.currentIndex];

                if (newPosition.isReturn) {
                    this.status = 'returning';
                } else {
                    this.status = 'flying';
                }

                // Log every 20th position to avoid spam
                if (this.currentIndex % 20 === 0) {
                    console.log(`Drone ${this.droneId} at ${Math.round(progressRatio * 100)}% - ${this.status}`);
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

        }, 120); // animation speed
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
        if (this.interval) clearInterval(this.interval);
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
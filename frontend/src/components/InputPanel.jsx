import React, { useState } from 'react';

/**
 * InputPanel
 * Allow operators to input new MedDispatchRec batches
 */
const InputPanel = ({ onAddBatch, isProcessing }) => {
    const [jsonInput, setJsonInput] = useState('');
    const [error, setError] = useState('');
    const [showExample, setShowExample] = useState(false);

    const handleSubmit = async () => {
        setError('');

        if (!jsonInput.trim()) {
            setError('Please enter medical dispatch records');
            return;
        }

        try {
            const parsed = JSON.parse(jsonInput);
            const records = Array.isArray(parsed) ? parsed : [parsed];

            // Validate according to actual MedDispatchRec structure
            records.forEach((rec, index) => {
                // Check if dispatch id exists
                if (rec.id === undefined || rec.id === null) {
                    throw new Error(`Record ${index + 1} missing required field 'id'`);
                }

                // Check if delivery coordinates exists
                if (!rec.delivery) {
                    throw new Error(`Record ${index + 1} missing required field 'delivery'`);
                }
                if (rec.delivery.lng === undefined || rec.delivery.lng === null) {
                    throw new Error(`Record ${index + 1} missing delivery.lng`);
                }
                if (rec.delivery.lat === undefined || rec.delivery.lat === null) {
                    throw new Error(`Record ${index + 1} missing delivery.lat`);
                }

                // Check if requirements object exists
                if (!rec.requirements) {
                    throw new Error(`Record ${index + 1} missing required field 'requirements'`);
                }

                // Check if requirements.capacity exists
                if (rec.requirements.capacity === undefined || rec.requirements.capacity === null) {
                    throw new Error(`Record ${index + 1} missing required field 'requirements.capacity'`);
                }

                // Validate types
                if (typeof rec.requirements.capacity !== 'number') {
                    throw new Error(`Record ${index + 1}: capacity must be a number`);
                }
                if (typeof rec.delivery.lng !== 'number') {
                    throw new Error(`Record ${index + 1}: delivery.lng must be a number`);
                }
                if (typeof rec.delivery.lat !== 'number') {
                    throw new Error(`Record ${index + 1}: delivery.lat must be a number`);
                }

                // Validate date format if present
                if (rec.date && !/^\d{4}-\d{2}-\d{2}$/.test(rec.date)) {
                    throw new Error(`Record ${index + 1}: date must be in format YYYY-MM-DD`);
                }

                // Validate time format if present
                if (rec.time && !/^\d{2}:\d{2}$/.test(rec.time)) {
                    throw new Error(`Record ${index + 1}: time must be in format HH:mm`);
                }

                // Validate boolean fields
                if (rec.requirements.cooling !== undefined && typeof rec.requirements.cooling !== 'boolean') {
                    throw new Error(`Record ${index + 1}: cooling must be a boolean`);
                }
                if (rec.requirements.heating !== undefined && typeof rec.requirements.heating !== 'boolean') {
                    throw new Error(`Record ${index + 1}: heating must be a boolean`);
                }

                // Validate maxCost if not null
                if (rec.requirements.maxCost !== null && rec.requirements.maxCost !== undefined) {
                    if (typeof rec.requirements.maxCost !== 'number') {
                        throw new Error(`Record ${index + 1}: maxCost must be a number or null`);
                    }
                }
            });

            await onAddBatch(records);
            setJsonInput(''); // Clear on success
        } catch (err) {
            setError(err.message || 'Invalid JSON format');
        }
    };

    const loadExample = () => {
        setJsonInput(EXAMPLE_JSON);
        setShowExample(false);
    };

    return (
        <div style={styles.panel}>
            <h3 style={styles.header}>📦 Add Medical Dispatches</h3>

            <div style={styles.inputGroup}>
                <label style={styles.label}>
                    MedDispatchRec JSON:
                </label>
                <textarea
                    style={styles.textarea}
                    value={jsonInput}
                    onChange={(e) => setJsonInput(e.target.value)}
                    placeholder='Enter JSON array of MedDispatchRec objects...'
                    rows={10}
                    disabled={isProcessing}
                />

                {error && (
                    <div style={styles.error}>
                        ⚠️ {error}
                    </div>
                )}

                <div style={styles.buttonGroup}>
                    <button
                        style={styles.primaryButton}
                        onClick={handleSubmit}
                        disabled={isProcessing || !jsonInput.trim()}
                    >
                        {isProcessing ? 'Processing...' : 'Add Batch & Calculate Path'}
                    </button>

                    <button
                        style={styles.secondaryButton}
                        onClick={() => setShowExample(!showExample)}
                    >
                        {showExample ? 'Hide' : 'Show'} Example
                    </button>
                </div>

                {showExample && (
                    <div style={styles.exampleBox}>
                        <h4 style={styles.exampleTitle}>Example Format:</h4>
                        <pre style={styles.exampleCode}>{EXAMPLE_JSON}</pre>
                        <button
                            style={styles.secondaryButton}
                            onClick={loadExample}
                        >
                            Load This Example
                        </button>
                    </div>
                )}
            </div>

            <div style={styles.infoBox}>
                <h4 style={styles.infoTitle}>ℹ️ Instructions:</h4>
                <ul style={styles.infoList}>
                    <li>Enter one or more MedDispatchRec objects as JSON</li>
                    <li><strong>Required:</strong> id, delivery (lng/lat), requirements.capacity</li>
                    <li><strong>Optional:</strong> date, time, cooling, heating, maxCost</li>
                    <li>maxCost can be null or a number</li>
                    <li>Multiple batches can be added</li>
                    <li>Each batch will be assigned a unique color on the map</li>
                </ul>
            </div>
        </div>
    );
};

const EXAMPLE_JSON = `[
  {
    "id": 1,
    "date": "2025-12-23",
    "time": "14:30",
    "requirements": {
      "capacity": 0.75,
      "cooling": false,
      "heating": true,
      "maxCost": 13.5
    },
    "delivery": {
      "lng": -3.189,
      "lat": 55.941
    }
  },
  {
    "id": 2,
    "date": "2025-12-23",
    "time": "14:30",
    "requirements": {
      "capacity": 0.15,
      "cooling": false,
      "heating": false,
      "maxCost": 10.5
    },
    "delivery": {
      "lng": -3.189,
      "lat": 55.951
    }
  },
  {
    "id": 3,
    "date": "2025-12-22",
    "time": "14:30",
    "requirements": {
      "capacity": 0.85,
      "cooling": false,
      "heating": false,
      "maxCost": 15.0
    },
    "delivery": {
      "lng": -3.183,
      "lat": 55.95
    }
  },
  {
    "id": 4,
    "date": "2025-12-23",
    "time": "14:30",
    "requirements": {
      "capacity": 0.65,
      "cooling": false,
      "heating": true,
      "maxCost": null
    },
    "delivery": {
      "lng": -3.213,
      "lat": 55.94
    }
  }
]`;

const styles = {
    panel: {
        background: 'white',
        borderRadius: '8px',
        padding: '16px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        marginBottom: '16px'
    },
    header: {
        margin: '0 0 16px 0',
        fontSize: '18px',
        fontWeight: 'bold'
    },
    inputGroup: {
        marginBottom: '16px'
    },
    label: {
        display: 'block',
        marginBottom: '8px',
        fontWeight: '600',
        fontSize: '14px',
        color: '#333'
    },
    textarea: {
        width: '100%',
        padding: '12px',
        borderRadius: '6px',
        border: '1px solid #DDD',
        fontFamily: 'monospace',
        fontSize: '13px',
        resize: 'vertical',
        boxSizing: 'border-box'
    },
    error: {
        background: '#FADBD8',
        color: '#C0392B',
        padding: '8px 12px',
        borderRadius: '4px',
        marginTop: '8px',
        fontSize: '13px',
        border: '1px solid #E74C3C'
    },
    buttonGroup: {
        display: 'flex',
        gap: '12px',
        marginTop: '12px'
    },
    primaryButton: {
        flex: 1,
        background: '#3498DB',
        color: 'white',
        border: 'none',
        borderRadius: '6px',
        padding: '12px 24px',
        fontSize: '14px',
        fontWeight: 'bold',
        cursor: 'pointer',
        transition: 'background 0.2s'
    },
    secondaryButton: {
        background: '#95A5A6',
        color: 'white',
        border: 'none',
        borderRadius: '6px',
        padding: '12px 24px',
        fontSize: '14px',
        fontWeight: 'bold',
        cursor: 'pointer',
        transition: 'background 0.2s'
    },
    exampleBox: {
        background: '#F8F9FA',
        border: '1px solid #E0E0E0',
        borderRadius: '6px',
        padding: '12px',
        marginTop: '12px'
    },
    exampleTitle: {
        margin: '0 0 8px 0',
        fontSize: '14px',
        fontWeight: '600'
    },
    exampleCode: {
        background: '#2C3E50',
        color: '#ECF0F1',
        padding: '12px',
        borderRadius: '4px',
        fontSize: '12px',
        overflow: 'auto',
        margin: '8px 0'
    },
    infoBox: {
        background: 'linear-gradient(135deg, #b2a0e8 0%, #9ec3ff 100%)',
        border: '1px solid #AED6F1',
        borderRadius: '6px',
        padding: '12px'
    },
    infoTitle: {
        margin: '0 0 8px 0',
        fontSize: '14px',
        fontWeight: '700',
        color: '#ffffff'
    },
    infoList: {
        margin: '0',
        paddingLeft: '20px',
        fontSize: '13px',
        color: '#ffffff'
    }
};

export default InputPanel;

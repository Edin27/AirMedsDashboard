import React, { useState } from 'react';

/**
 * InputPanel - Allows operators to input new MedDispatchRec batches
 */
const InputPanel = ({ onAddBatch, isProcessing }) => {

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

};

export default InputPanel;

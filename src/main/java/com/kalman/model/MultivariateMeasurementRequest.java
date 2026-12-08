package com.kalman.model;

import com.simon_busk_larsen.matrix.Matrix;
import lombok.Data;

@Data
public class MultivariateMeasurementRequest {

    private double[] measurement;

    public Matrix getMeasurement() {
        return new Matrix(measurement);
    }

}

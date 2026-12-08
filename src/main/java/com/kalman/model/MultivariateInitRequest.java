package com.kalman.model;

import com.kalman.model.validators.ExtendedCheck;
import com.kalman.model.validators.Finite;
import com.kalman.model.validators.MatrixSize;
import com.kalman.model.validators.PositiveDefinite;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import com.simon_busk_larsen.matrix.*;

@Data
@GroupSequence({MultivariateInitRequest.class ,ExtendedCheck.class})
@MatrixSize(groups = ExtendedCheck.class)
public class MultivariateInitRequest {
    @NotEmpty
    @Finite
    private double[] initialState;
    @NotEmpty
    @Finite
    @PositiveDefinite
    private double[][] measurementNoise;
    @Finite
    @PositiveDefinite(semiPositive = true)
    private double[][] processNoise;
    @Finite
    private double[][] stateTransition;
    @Finite
    private double[][] observationModel;
    @Finite
    private double [][] initialUncertainty;


    public Matrix getInitialState() {
        return new Matrix(initialState);
    }

    public Matrix getProcessNoise() {
        if (processNoise != null) {
            return new Matrix(processNoise);
        } else {
            return new Matrix(initialState.length, initialState.length);
        }
    }

    public Matrix getMeasurementNoise() {
        return new Matrix(measurementNoise);
    }

    public Matrix getStateTransition() {
        if (stateTransition != null) {
            return new Matrix(stateTransition);
        } else {
            return new Matrix(initialState.length);
        }
    }

    public Matrix getObservationModel() {
        if (observationModel != null) {
            return new Matrix(observationModel);
        } else {
            return new Matrix(initialState.length);
        }
    }

    public Matrix getInitialUncertainty() {
        if (initialUncertainty != null) {
            return new Matrix(initialUncertainty);
        } else {
            return getMeasurementNoise();
        }
    }
}

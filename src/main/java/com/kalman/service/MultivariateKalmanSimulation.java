package com.kalman.service;

import com.kalman.model.MultivariateStepResult;
import com.simon_busk_larsen.matrix.Matrix;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Random;

public class MultivariateKalmanSimulation {
    @Getter
    MultivariateKalmanFilter filter;
    @Setter
    double varianceX;
    @Setter
    double varianceY;
    @Setter
    double startX;
    @Setter
    double startY;
    @Setter
    double velocityX;
    @Setter
    double velocityY;

    private final Random rng = new Random();

    public ArrayList<MultivariateStepResult> simulate(int steps) {
        ArrayList<MultivariateStepResult> result = new ArrayList<>();
        double[] measurement = measurement(0);
        double[] initialEstimate = new double[]{measurement[0], measurement[1], velocityX, velocityY};
        Matrix uncertainty = new Matrix(new double[][]{{varianceX, 0, 0, 0}, {0, varianceY, 0, 0}, {0,0, varianceX * 5, 0}, {0,0,0, varianceY*5}});
        Matrix measurementNoise = new Matrix(new double[][]{{varianceX, 0}, {0, varianceY}});
        Matrix stateTransition = new Matrix(new double[][]{{1,0,1,0}, {0,1,0,1}, {0,0,1,0}, {0,0,0,1}});
        Matrix observationModel = new Matrix(new double[][]{{1,0,0,0},{0,1,0,0}});
        filter = new MultivariateKalmanFilter(new Matrix(initialEstimate), uncertainty,new Matrix(4,4), measurementNoise, stateTransition, observationModel);
        result.add(new MultivariateStepResult(filter.getStep(), measurement, filter.getEstimate(), filter.getUncertainty(), filter.getKalmanGain()));
        for (int i = 1; i <= steps; i++) {
            measurement = measurement(i);
            filter.update(new Matrix(measurement));
            result.add(new MultivariateStepResult(filter.getStep(), measurement, filter.getEstimate(), filter.getUncertainty(), filter.getKalmanGain()));
        }
        return result;
    }

    private double[] measurement(int step) {
        double[] measurement = new double[2];
        measurement[0] = startX + velocityX*step + rng.nextGaussian() * Math.sqrt(varianceX);
        measurement[1] = startY + velocityY*step + rng.nextGaussian() * Math.sqrt(varianceY);
        return measurement;
    }
}

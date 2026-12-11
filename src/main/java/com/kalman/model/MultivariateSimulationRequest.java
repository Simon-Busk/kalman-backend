package com.kalman.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class MultivariateSimulationRequest {

    @NotNull
    @Positive
    private int numberOfMeasurements;

    @NotNull
    @Positive
    private double varianceX;

    @NotNull
    @Positive
    private double varianceY;

    @NotNull
    private double startX;
    @NotNull
    private double startY;

    @NotNull
    private double velocityX;
    @NotNull
    private double velocityY;
}

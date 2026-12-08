package com.kalman.service;

import com.kalman.service.exceptions.InvalidMeasurementException;
import com.simon_busk_larsen.matrix.Matrix;
import lombok.Getter;

/**
 * Simple N-D Kalman filter engine.
 * Stateful: each instance tracks its own estimate (x) and uncertainty (P).
 * Designed to be held inside a session-scoped Spring bean so that one filter
 * instance corresponds to exactly one client session.
 * Algorithm (per update call)
 * ───────────────────────────
 *  Predict:
 *    x⁻ = F*x           (state does not change on its own – constant model) ->
 *    P⁻ = F*P*F^T + Q       (uncertainty grows by process noise)
 *  Update:
 *    K  = P*H^T⁻*(H*P*H^T + R)^-1            (Kalman gain)
 *    x  = x⁻ + K · (z − H*x⁻)       (fuse measurement z into estimate)
 *    P  = (I − K*H) · P⁻ * (I-K*H)^T + K*R*K^T             (reduce uncertainty)
 */
public class MultivariateKalmanFilter {
    private final Matrix Q; // Process uncertainty n_x*n_x
    private final Matrix R; // Measurement uncertainty n_z*n_z
    private final Matrix F; //State transition matrix. n_x*n_x
    private final Matrix H; //Observation model (difference between measurement and wanted state) n_z*n_x

    private Matrix x; // State estimate n_x*1
    private Matrix P; // Uncertainty for estimate  n_x*n_x
    private Matrix z; //Latest measurement (n_z*1).

    @Getter
    private int step = 0;

    public MultivariateKalmanFilter(Matrix initialEstimate,
                                    Matrix initialUncertainty,
                                    Matrix processNoise,
                                    Matrix measurementNoise,
                                    Matrix stateTransition,
                                    Matrix observation) {
        this.x = initialEstimate;
        this.P = initialUncertainty;
        this.Q = processNoise;
        this.R = measurementNoise;
        this.F = stateTransition;
        this.H = observation;
    }

    public void update(Matrix measurement) {
        if (measurement.getNumRows() != H.getNumRows()) {
            String errorMessage = "Number of data points in the measurement doesn't fit the filter.";
            errorMessage += "\nDatapoints in filters observation model: " + H.getNumRows();
            errorMessage += "\nDatapoints in measurement: " + measurement.getNumRows();
            throw new InvalidMeasurementException(errorMessage);
        }
        z = measurement;

        // Prediction (First measurement is measurement of the initial estimate)
        Matrix pPred;
        Matrix xPred;
        if (step > 0) {
            pPred = (F.mult(P).mult(F.transpose())).plus(Q);
            xPred = F.mult(x);
        } else {
            pPred = P;
            xPred = x;
        }

        // Update
        //Kalman gain
        Matrix S = H.mult(pPred).mult(H.transpose()).plus(R);
        Matrix k = pPred.mult(H.transpose()).mult(S.inverse());
        // New state estimate
        x = xPred.plus(k.mult(measurement.minus(H.mult(xPred))));
        // New covariance matrix
        Matrix IK = new Matrix(P.getNumRows()).minus(k.mult(H));
        P = IK.mult(pPred).mult(IK.transpose()).plus(k.mult(R).mult(k.transpose()));
        // Step update
        step++;
    }

    public double[] getEstimate() {
        return x.toArray();
    }

    public double[][] getUncertainty() { return P.toArray2(); }

    // Returns the next kalman gain (independent of the measurement).
    public double[][] getKalmanGain() {
            Matrix pPred = (F.mult(P).mult(F.transpose())).plus(Q);
            Matrix S = H.mult(pPred).mult(H.transpose()).plus(R);
            Matrix KGain = pPred.mult(H.transpose()).mult(S.inverse());
        return KGain.toArray2();
    }
    public double[] getLatestMeasurement() {
        return z.toArray();
    }
}

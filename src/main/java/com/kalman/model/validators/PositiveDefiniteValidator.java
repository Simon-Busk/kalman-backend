package com.kalman.model.validators;

import com.simon_busk_larsen.matrix.Complex;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.simon_busk_larsen.matrix.Matrix;

public class PositiveDefiniteValidator implements ConstraintValidator<PositiveDefinite, double[][]> {

    private boolean semiPositive;

    @Override
    public void initialize(PositiveDefinite annotation) {
        this.semiPositive = annotation.semiPositive();
    }

    @Override
    public boolean isValid(double[][] matrix, ConstraintValidatorContext context) {
        // Null/empty check should be done before this.
        if (matrix == null) {
            return true;
        }
        //Check for square matrix
        if (matrix.length != matrix[0].length) {
            return fail(context, "Matrix must be a square matrix.");
        }

        Matrix matrixRep = new Matrix(matrix);
        //Check symmetry
        if (!matrixRep.symmetric()) {
            return fail(context, "Matrix must be symmetrical.");
        }

        //Check eigenvalues to guarantee positive definite
        Complex[] eigenValues =  matrixRep.eigenvalues();
        for (int i = 0; i < matrix.length; i++) {
            double eigenValue = eigenValues[i].real();
            if (semiPositive) {
                if (eigenValue < 0) {
                    return fail(context, "Matrix must be semi positive definite but found eigenvalue less than 0, eigenvalue: " + eigenValue + ".");
                }
            } else {
                if (eigenValue <= 0) {
                    return fail(context, "Matrix must be positive definite but found eigenvalue less than or equal to 0, eigenvalue: " + eigenValue + ".");
                }
            }
        }

        return true;
    }

    private boolean fail(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }
}

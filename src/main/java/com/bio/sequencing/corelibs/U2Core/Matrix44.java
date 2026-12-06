package com.bio.sequencing.corelibs.U2Core;

import java.util.Arrays;

/**
 * Represents a 4x4 homogeneous transformation matrix.
 *
 * Uses column vectors:
 *
 * result = matrix * vector
 *
 * Translation is stored in the last column.
 */
public class Matrix44 {

    private static final int SIZE = 4;

    private final double[][] data;

    public Matrix44() {
        data = new double[SIZE][SIZE];
        setIdentity();
    }

    public Matrix44(double[][] values) {

        if (values == null ||
                values.length != SIZE) {
            throw new IllegalArgumentException(
                    "Matrix must have 4 rows");
        }

        data = new double[SIZE][SIZE];

        for (int i = 0; i < SIZE; i++) {

            if (values[i] == null ||
                    values[i].length != SIZE) {
                throw new IllegalArgumentException(
                        "Matrix must have 4 columns");
            }

            System.arraycopy(
                    values[i], 0,
                    data[i], 0,
                    SIZE);
        }
    }

    // Identity matrix

    public void setIdentity() {

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                data[row][col] =
                        row == col ? 1.0 : 0.0;
            }
        }
    }

    public static Matrix44 identity() {
        return new Matrix44();
    }

    // Matrix access

    public double get(int row, int col) {
        return data[row][col];
    }

    public void set(int row, int col, double value) {
        data[row][col] = value;
    }

    public double[][] getData() {

        double[][] copy = new double[SIZE][SIZE];

        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(
                    data[i], 0,
                    copy[i], 0,
                    SIZE);
        }

        return copy;
    }

    // Matrix multiplication

    public Matrix44 multiply(Matrix44 other) {

        Matrix44 result = new Matrix44();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                double sum = 0;

                for (int k = 0; k < SIZE; k++) {
                    sum += data[row][k] *
                            other.data[k][col];
                }

                result.data[row][col] = sum;
            }
        }

        return result;
    }

    public void multiplyInPlace(Matrix44 other) {

        Matrix44 result = multiply(other);

        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(
                    result.data[row], 0,
                    data[row], 0,
                    SIZE);
        }
    }

    // Translation

    public static Matrix44 translation(
            double x,
            double y,
            double z) {

        Matrix44 matrix = identity();

        matrix.data[0][3] = x;
        matrix.data[1][3] = y;
        matrix.data[2][3] = z;

        return matrix;
    }

    // Scaling

    public static Matrix44 scaling(
            double x,
            double y,
            double z) {

        Matrix44 matrix = new Matrix44();

        matrix.data[0][0] = x;
        matrix.data[1][1] = y;
        matrix.data[2][2] = z;
        matrix.data[3][3] = 1.0;

        return matrix;
    }

    // Rotation around X axis

    public static Matrix44 rotationX(double radians) {

        Matrix44 matrix = identity();

        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        matrix.data[1][1] = cos;
        matrix.data[1][2] = -sin;

        matrix.data[2][1] = sin;
        matrix.data[2][2] = cos;

        return matrix;
    }

    // Rotation around Y axis

    public static Matrix44 rotationY(double radians) {

        Matrix44 matrix = identity();

        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        matrix.data[0][0] = cos;
        matrix.data[0][2] = sin;

        matrix.data[2][0] = -sin;
        matrix.data[2][2] = cos;

        return matrix;
    }

    // Rotation around Z axis

    public static Matrix44 rotationZ(double radians) {

        Matrix44 matrix = identity();

        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        matrix.data[0][0] = cos;
        matrix.data[0][1] = -sin;

        matrix.data[1][0] = sin;
        matrix.data[1][1] = cos;

        return matrix;
    }

    // Transpose

    public Matrix44 transpose() {

        Matrix44 result = new Matrix44();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                result.data[row][col] =
                        data[col][row];
            }
        }

        return result;
    }

    // Determinant

    public double determinant() {
        return determinant(data);
    }

    private double determinant(double[][] matrix) {

        double result = 0;

        for (int col = 0; col < SIZE; col++) {

            double[][] minor = new double[3][3];

            for (int row = 1; row < SIZE; row++) {

                int minorCol = 0;

                for (int j = 0; j < SIZE; j++) {

                    if (j == col) {
                        continue;
                    }

                    minor[row - 1][minorCol++] =
                            matrix[row][j];
                }
            }

            double minorDet =
                    minor[0][0] *
                            (minor[1][1] * minor[2][2]
                                    - minor[1][2] * minor[2][1])
                            - minor[0][1] *
                            (minor[1][0] * minor[2][2]
                                    - minor[1][2] * minor[2][0])
                            + minor[0][2] *
                            (minor[1][0] * minor[2][1]
                                    - minor[1][1] * minor[2][0]);

            result += Math.pow(-1, col) *
                    matrix[0][col] * minorDet;
        }

        return result;
    }

    // Inverse

    public Matrix44 inverse() {

        double[][] augmented = new double[4][8];

        for (int row = 0; row < SIZE; row++) {

            System.arraycopy(
                    data[row], 0,
                    augmented[row], 0,
                    SIZE);

            augmented[row][row + SIZE] = 1.0;
        }

        for (int col = 0; col < SIZE; col++) {

            int pivot = col;

            for (int row = col + 1; row < SIZE; row++) {
                if (Math.abs(augmented[row][col]) >
                        Math.abs(augmented[pivot][col])) {
                    pivot = row;
                }
            }

            if (Math.abs(augmented[pivot][col]) < 1e-12) {
                throw new ArithmeticException(
                        "Matrix is singular and cannot be inverted");
            }

            double[] temp = augmented[col];
            augmented[col] = augmented[pivot];
            augmented[pivot] = temp;

            double divisor = augmented[col][col];

            for (int j = 0; j < 8; j++) {
                augmented[col][j] /= divisor;
            }

            for (int row = 0; row < SIZE; row++) {

                if (row == col) {
                    continue;
                }

                double factor = augmented[row][col];

                for (int j = 0; j < 8; j++) {
                    augmented[row][j] -=
                            factor * augmented[col][j];
                }
            }
        }

        Matrix44 result = new Matrix44();

        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(
                    augmented[row], SIZE,
                    result.data[row], 0,
                    SIZE);
        }

        return result;
    }

    // Transform a 3D point

    public double[] transformPoint(
            double x,
            double y,
            double z) {

        double[] vector = {x, y, z, 1.0};

        double[] result = new double[4];

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                result[row] +=
                        data[row][col] * vector[col];
            }
        }

        double w = result[3];

        if (Math.abs(w) < 1e-12) {
            throw new ArithmeticException(
                    "Invalid homogeneous coordinate");
        }

        return new double[]{
                result[0] / w,
                result[1] / w,
                result[2] / w
        };
    }

    // Transform a direction vector (ignores translation)

    public double[] transformDirection(
            double x,
            double y,
            double z) {

        double[] vector = {x, y, z};

        double[] result = new double[3];

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                result[row] +=
                        data[row][col] * vector[col];
            }
        }

        return result;
    }

    // Copy

    public Matrix44 copy() {
        return new Matrix44(data);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(data);
    }
}
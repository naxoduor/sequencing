package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MsaDistanceMatrix {

    private final List<String> sequenceNames;

    private final double[][] distances;

    public MsaDistanceMatrix(List<String> sequenceNames) {

        this.sequenceNames =
                new ArrayList<>(sequenceNames);

        this.distances =
                new double[sequenceNames.size()]
                        [sequenceNames.size()];
    }

    public void setDistance(
            int row,
            int column,
            double distance) {

        distances[row][column] = distance;
        distances[column][row] = distance;
    }

    public double getDistance(int row, int column) {
        return distances[row][column];
    }

    public double[][] getDistances() {

        double[][] copy =
                new double[distances.length][];

        for (int i = 0; i < distances.length; i++) {
            copy[i] = distances[i].clone();
        }

        return copy;
    }

    public List<String> getSequenceNames() {
        return Collections.unmodifiableList(
                sequenceNames);
    }

    public int size() {
        return distances.length;
    }
}
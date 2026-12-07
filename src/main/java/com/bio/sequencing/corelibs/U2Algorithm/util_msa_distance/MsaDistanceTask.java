package com.bio.sequencing.corelibs.U2Algorithm.util_msa_distance;

import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSA;
import com.bio.sequencing.corelibs.U2Core.datatype.msa.MSARow;
import com.bio.sequencing.plugins.external_tool_support.Task;

import java.util.List;

public class MsaDistanceTask extends Task {

    private final MSA msa;

    private final MsaDistanceAlgorithm algorithm;

    private final boolean excludeGaps;

    private MsaDistanceMatrix result;

    public MsaDistanceTask(
            MSA msa,
            MsaDistanceAlgorithm algorithm,
            boolean excludeGaps) {

        super("Calculate MSA distance matrix");

        this.msa = msa;
        this.algorithm = algorithm;
        this.excludeGaps = excludeGaps;
    }

    @Override
    public void execute() {

        List<MSARow> rows = msa.getRows();

        int count = rows.size();

        List<String> names = rows.stream()
                .map(MSARow::getName)
                .toList();

        result = new MsaDistanceMatrix(names);

        int totalPairs = count * (count - 1) / 2;
        int completedPairs = 0;

        for (int i = 0; i < count; i++) {

            checkCancellation();

            result.setDistance(i, i, 0.0);

            for (int j = i + 1; j < count; j++) {

                checkCancellation();

                double distance =
                        algorithm.calculateDistance(
                                rows.get(i).getSequence(),
                                rows.get(j).getSequence(),
                                excludeGaps
                        );

                result.setDistance(i, j, distance);

                completedPairs++;

                int progress = totalPairs == 0
                        ? 100
                        : completedPairs * 100 / totalPairs;

                setProgress(progress);
            }
        }

        setProgress(100);
    }

    private void setProgress(int i) {

    }

    private void checkCancellation() {

    }

    public MsaDistanceMatrix getResult() {
        return result;
    }
}
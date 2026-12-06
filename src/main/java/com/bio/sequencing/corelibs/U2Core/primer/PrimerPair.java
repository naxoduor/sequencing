package com.bio.sequencing.corelibs.U2Core.primer;


import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.Objects;

public class PrimerPair {

    private Primer forwardPrimer;
    private Primer reversePrimer;

    private U2Region productRegion;

    private int productSize;

    public PrimerPair(
            Primer forwardPrimer,
            Primer reversePrimer) {

        this.forwardPrimer =
                Objects.requireNonNull(forwardPrimer);

        this.reversePrimer =
                Objects.requireNonNull(reversePrimer);

        if (forwardPrimer.getType() == PrimerType.REVERSE ||
                reversePrimer.getType() == PrimerType.FORWARD) {

            throw new IllegalArgumentException(
                    "Invalid primer orientation");
        }
    }

    public Primer getForwardPrimer() {
        return forwardPrimer;
    }

    public void setForwardPrimer(Primer primer) {
        this.forwardPrimer = Objects.requireNonNull(primer);
    }

    public Primer getReversePrimer() {
        return reversePrimer;
    }

    public void setReversePrimer(Primer primer) {
        this.reversePrimer = Objects.requireNonNull(primer);
    }

    public U2Region getProductRegion() {
        return productRegion;
    }

    public void setProductRegion(U2Region productRegion) {
        this.productRegion = productRegion;
        this.productSize = Math.toIntExact(
                productRegion.getLength());
    }

    public int getProductSize() {
        return productSize;
    }

    public double getMeltingTemperatureDifference() {
        return Math.abs(
                forwardPrimer.getMeltingTemperature()
                        - reversePrimer.getMeltingTemperature());
    }

    public boolean hasCompatibleMeltingTemperatures(
            double maximumDifference) {

        return getMeltingTemperatureDifference()
                <= maximumDifference;
    }

    @Override
    public String toString() {
        return "PrimerPair{" +
                "forward=" + forwardPrimer.getSequence() +
                ", reverse=" + reversePrimer.getSequence() +
                ", productSize=" + productSize +
                '}';
    }
}
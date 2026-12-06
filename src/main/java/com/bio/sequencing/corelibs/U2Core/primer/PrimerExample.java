package com.bio.sequencing.corelibs.U2Core.primer;


import com.bio.sequencing.corelibs.U2Core.models.U2Region;

public class PrimerExample {

    public static void main(String[] args) {

        Primer forward = new Primer(
                "Forward_Primer",
                "ATGCGTACGTAGCTAG");

        forward.setType(PrimerType.FORWARD);

        Primer reverse = new Primer(
                "Reverse_Primer",
                "CTAGCTACGTACGCAT");

        reverse.setType(PrimerType.REVERSE);

        forward.setBindingRegion(new U2Region(100, 16));

        reverse.setBindingRegion(new U2Region(400, 16));

        PrimerPair pair = new PrimerPair(
                forward, reverse);

        pair.setProductRegion(
                new U2Region(100, 316));

        System.out.println("Forward: " + forward);
        System.out.println("Reverse: " + reverse);

        System.out.println(
                "Forward GC: " + forward.getGcContent());

        System.out.println(
                "Forward Tm: " +
                        forward.getMeltingTemperature());

        System.out.println(
                "Tm difference: " +
                        pair.getMeltingTemperatureDifference());

        System.out.println(
                "PCR product size: " +
                        pair.getProductSize());

        System.out.println(
                "Reverse complement: " +
                        forward.getReverseComplement());

        System.out.println(
                "GC clamp: " +
                        PrimerAnalyzer.hasGcClamp(
                                forward.getSequence()));
    }
}
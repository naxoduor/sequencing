package com.bio.sequencing.corelibs.U2Core.annotation;


import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.List;

public class AnnotationExample {

    public static void main(String[] args) {

        // Create gene location
        U2Location geneLocation = new U2Location(
                List.of(
                        new U2Region(100, 150),
                        new U2Region(350, 120),
                        new U2Region(600, 200)
                ),
                U2Strand.DIRECT
        );

        // Create gene annotation
        Annotation gene = new Annotation(
                "gene-001",
                "BRCA1",
                AnnotationType.GENE,
                geneLocation
        );

        gene.addQualifier("gene", "BRCA1");
        gene.addQualifier("locus_tag", "BRCA1_001");
        gene.addQualifier("organism", "Homo sapiens");
        gene.addQualifier("note", "Example gene annotation");

        // Create annotation group
        AnnotationGroup group =
                new AnnotationGroup("Genes");

        group.addAnnotation(gene);

        // Create annotation table
        AnnotationTable table =
                new AnnotationTable("Sequence Annotations");

        table.addGroup(group);

        System.out.println(gene);

        System.out.println(
                "Total gene length: " + gene.getLength());

        System.out.println(
                "Gene start: " + gene.getStart());

        System.out.println(
                "Gene end: " + gene.getEnd());
    }
}
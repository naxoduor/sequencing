package com.bio.sequencing.corelibs.U2Core.task;

public class AlignmentPipeline {

    public static void main(String[] args) throws Exception {

        TaskScheduler scheduler = new TaskScheduler(4);

//        UgeneTask readTask = new ReadFastaTask();

        UgeneTask mafftTask = new MafftTask(
                "input.fasta",
                "mafft.fasta"
        );

//        UgeneTask clustalTask = new ClustalWTask(
//                "mafft.fasta",
//                "clustal.aln"
//        );
//
//        UgeneTask kalignTask = new KalignTask(
//                "clustal.aln",
//                "kalign.aln"
//        );

        // Define dependencies.
//        mafftTask.addSubTask(readTask);
//        clustalTask.addSubTask(mafftTask);
//        kalignTask.addSubTask(clustalTask);

        try {
//            scheduler.schedule(kalignTask).get();
        } finally {
            scheduler.shutdown();
            scheduler.awaitTermination();
        }
    }
}
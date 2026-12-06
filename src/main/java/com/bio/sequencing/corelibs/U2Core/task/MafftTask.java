package com.bio.sequencing.corelibs.U2Core.task;

public class MafftTask extends UgeneTask {

    private final String inputFile;
    private final String outputFile;

    public MafftTask(String inputFile, String outputFile) {
        super("MAFFT Alignment", 10);
        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }

    @Override
    public void prepare() {
        System.out.println("Preparing MAFFT...");
    }

    @Override
    public void run() throws Exception {

        ProcessBuilder builder = new ProcessBuilder(
                "mafft",
                "--auto",
                inputFile
        );

        builder.redirectOutput(
                new java.io.File(outputFile));

        Process process = builder.start();

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException(
                    "MAFFT failed: " + exitCode);
        }
    }

    @Override
    public void onTaskFinished() {
        System.out.println("MAFFT alignment completed");
    }
}
package com.bio.sequencing.corelibs.U2Core.task;

public abstract class Task {

    private final String name;
    private String error;

    private TaskStatus status = TaskStatus.NEW;

    protected Task(String name) {
        this.name = name;
    }

    public abstract void prepare();

    public abstract void run();

    public abstract void report();

    public String getName() {
        return name;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }

    public boolean hasError() {
        return error != null;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
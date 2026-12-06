package com.bio.sequencing.corelibs.U2Core.task;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

public abstract class UgeneTask {

    public enum State {
        NEW,
        PREPARING,
        READY,
        RUNNING,
        FINISHED,
        FAILED,
        CANCELLED
    }

    private final String taskId;
    private final String name;
    private final int priority;

    private final AtomicReference<State> state =
            new AtomicReference<>(State.NEW);

    private final List<UgeneTask> subTasks =
            new CopyOnWriteArrayList<>();

    private volatile Throwable error;
    private volatile double progress;

    protected UgeneTask(String name, int priority) {
        this.taskId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.priority = priority;
    }

    public abstract void prepare() throws Exception;

    public abstract void run() throws Exception;

    public void onSubTaskFinished(UgeneTask subTask) throws Exception {
        // Override in parent tasks.
    }

    public void onTaskFinished() throws Exception {
        // Override when task completes.
    }

    public void onTaskFailed(Throwable error) {
        // Override for failure handling.
    }

    public void addSubTask(UgeneTask task) {
        subTasks.add(task);
    }

    public List<UgeneTask> getSubTasks() {
        return List.copyOf(subTasks);
    }

    public void setProgress(double progress) {
        this.progress = Math.max(0, Math.min(100, progress));
    }

    public double getProgress() {
        return progress;
    }

    public boolean cancel() {
        return state.compareAndSet(State.NEW, State.CANCELLED)
                || state.compareAndSet(State.READY, State.CANCELLED)
                || state.compareAndSet(State.RUNNING, State.CANCELLED);
    }

    public String getTaskId() {
        return taskId;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    public State getState() {
        return state.get();
    }

    public boolean transition(State expected, State next) {
        return state.compareAndSet(expected, next);
    }

    public void setState(State next) {
        state.set(next);
    }

    public void setError(Throwable error) {
        this.error = error;
    }

    public Throwable getError() {
        return error;
    }
}
package com.bio.sequencing.corelibs.U2Core.task;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TaskScheduler implements AutoCloseable {

    private final PriorityBlockingQueue<TaskNode> readyQueue =
            new PriorityBlockingQueue<>();

    private final Map<UgeneTask, TaskNode> nodes =
            new ConcurrentHashMap<>();

    private final List<Thread> workers =
            new ArrayList<>();

    private final AtomicLong sequence = new AtomicLong();

    private volatile boolean running = true;

    public TaskScheduler(int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException(
                    "Thread count must be positive");
        }

        for (int i = 0; i < threadCount; i++) {
            Thread worker = new Thread(
                    this::workerLoop,
                    "UGENE-Worker-" + i
            );

            worker.start();
            workers.add(worker);
        }
    }

    public synchronized CompletableFuture<UgeneTask> schedule(
            UgeneTask task) {

        register(task);

        return nodes.get(task).completion;
    }

    private void register(UgeneTask task) {

        if (nodes.containsKey(task)) {
            return;
        }

        TaskNode node = new TaskNode(
                task,
                sequence.incrementAndGet()
        );

        nodes.put(task, node);

        for (UgeneTask child : task.getSubTasks()) {
            register(child);

            TaskNode childNode = nodes.get(child);

            childNode.dependents.add(node);
            node.remainingDependencies++;
        }

        if (node.remainingDependencies == 0) {
            enqueue(node);
        }
    }

    private void enqueue(TaskNode node) {

        if (node.task.getState() == UgeneTask.State.CANCELLED) {
            failNode(node,
                    new CancellationException("Task cancelled"));
            return;
        }

        node.task.setState(UgeneTask.State.READY);
        readyQueue.offer(node);
    }

    private void workerLoop() {

        while (running || !readyQueue.isEmpty()) {

            try {
                TaskNode node = readyQueue.poll(
                        500, TimeUnit.MILLISECONDS);

                if (node == null) {
                    continue;
                }

                execute(node);

            } catch (InterruptedException e) {
                if (!running) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void execute(TaskNode node) {

        UgeneTask task = node.task;

        if (task.getState() == UgeneTask.State.CANCELLED) {
            failNode(node,
                    new CancellationException("Task cancelled"));
            return;
        }

        try {
            task.setState(UgeneTask.State.PREPARING);

            task.prepare();

            task.setState(UgeneTask.State.READY);

            task.setState(UgeneTask.State.RUNNING);

            task.run();

            task.setProgress(100);

            task.setState(UgeneTask.State.FINISHED);

            task.onTaskFinished();

            completeNode(node);

        } catch (Throwable error) {

            task.setError(error);
            task.setState(UgeneTask.State.FAILED);

            task.onTaskFailed(error);

            failNode(node, error);
        }
    }

    private void completeNode(TaskNode node) {

        node.completion.complete(node.task);

        for (TaskNode parent : node.dependents) {

            try {
                parent.task.onSubTaskFinished(node.task);
            } catch (Exception e) {
                failNode(parent, e);
                continue;
            }

            if (parent.remainingDependencies.decrementAndGet() == 0) {
                enqueue(parent);
            }
        }
    }

    private void failNode(TaskNode node, Throwable error) {

        node.task.setError(error);
        node.task.setState(UgeneTask.State.FAILED);

        node.completion.completeExceptionally(error);

        for (TaskNode parent : node.dependents) {
            failNode(parent, error);
        }
    }

    public boolean cancel(UgeneTask task) {

        TaskNode node = nodes.get(task);

        if (node == null) {
            return false;
        }

        boolean cancelled = task.cancel();

        if (cancelled) {
            CancellationException error =
                    new CancellationException("Task cancelled");

            task.setError(error);
            node.completion.completeExceptionally(error);
        }

        return cancelled;
    }

    public Collection<UgeneTask> getTasks() {

        List<UgeneTask> result = new ArrayList<>();

        for (TaskNode node : nodes.values()) {
            result.add(node.task);
        }

        return Collections.unmodifiableList(result);
    }

    public void shutdown() {

        running = false;

        for (Thread worker : workers) {
            worker.interrupt();
        }
    }

    public void awaitTermination() throws InterruptedException {

        for (Thread worker : workers) {
            worker.join();
        }
    }

    @Override
    public void close() {
        shutdown();
    }

    private static class TaskNode
            implements Comparable<TaskNode> {

        final UgeneTask task;
        final long sequence;

        final AtomicInteger remainingDependencies =
                new AtomicInteger();

        final Set<TaskNode> dependents =
                ConcurrentHashMap.newKeySet();

        final CompletableFuture<UgeneTask> completion =
                new CompletableFuture<>();

        TaskNode(UgeneTask task, long sequence) {
            this.task = task;
            this.sequence = sequence;
        }

        @Override
        public int compareTo(TaskNode other) {

            int priorityComparison = Integer.compare(
                    other.task.getPriority(),
                    task.getPriority()
            );

            if (priorityComparison != 0) {
                return priorityComparison;
            }

            return Long.compare(sequence, other.sequence);
        }
    }
}
package com.urldownloader.worker;

import com.urldownloader.model.bean.AnalysisJob;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public final class JobQueue {

    private static final BlockingQueue<AnalysisJob> QUEUE = new LinkedBlockingQueue<>();

    private JobQueue() {
    }

    public static BlockingQueue<AnalysisJob> get() {
        return QUEUE;
    }

    public static void push(AnalysisJob job) {
        if (job != null) {
            QUEUE.offer(job);
        }
    }
}

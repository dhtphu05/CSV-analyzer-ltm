package com.urldownloader.worker;

import com.urldownloader.model.bean.AnalysisJob;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class JobQueueManager {

    private static final JobQueueManager INSTANCE = new JobQueueManager();

    private final BlockingQueue<AnalysisJob> queue = new LinkedBlockingQueue<>();

    private JobQueueManager() {
    }

    public static JobQueueManager getInstance() {
        return INSTANCE;
    }

    public void submit(AnalysisJob job) {
        queue.offer(job);
    }

    public AnalysisJob take() throws InterruptedException {
        return queue.take();
    }
}

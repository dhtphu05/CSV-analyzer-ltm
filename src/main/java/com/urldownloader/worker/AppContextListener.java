package com.urldownloader.worker;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final int WORKER_COUNT = 6;
    private Thread[] workerThreads;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        workerThreads = new Thread[WORKER_COUNT];
        for (int i = 0; i < WORKER_COUNT; i++) {
            Thread worker = new Thread(new AnalysisJobWorker(), "analysis-job-worker-" + i);
            worker.setDaemon(true);
            worker.start();
            workerThreads[i] = worker;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (workerThreads != null) {
            for (Thread worker : workerThreads) {
                if (worker != null && worker.isAlive()) {
                    worker.interrupt();
                }
            }
        }
    }
}

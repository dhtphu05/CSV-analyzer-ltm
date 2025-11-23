package com.urldownloader.worker;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    private Thread workerThread;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        workerThread = new Thread(new AnalysisJobWorker(), "analysis-job-worker");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }
}

package com.urldownloader.worker;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.dao.AnalysisJobDAO;
import com.urldownloader.util.AnalysisResult;
import com.urldownloader.util.CsvAnalyzer;
import com.urldownloader.util.CsvDownloader;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.concurrent.BlockingQueue;

public class AnalysisJobWorker implements Runnable {

    private final BlockingQueue<AnalysisJob> queue = JobQueue.get();
    private final AnalysisJobDAO jobDAO = new AnalysisJobDAO();
    private final WorkerStatus status = new WorkerStatus();

    @Override
    public void run() {
        String workerName = Thread.currentThread().getName();
        status.setWorkerName(workerName);
        status.setState("IDLE");
        WorkerRegistry.register(workerName, status);

        while (!Thread.currentThread().isInterrupted()) {
            try {
                AnalysisJob job = queue.take();
                processJob(job);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processJob(AnalysisJob job) {
        int jobId = job.getId();
        File csvFile = null;
        try {
            markProcessing(jobId, 0);
            jobDAO.updateStatusAndProgress(jobId, "DOWNLOADING", 0);

            csvFile = CsvDownloader.download(job.getUrl(), jobId, jobDAO);
            markProgress(30);
            long expectedRows = CsvAnalyzer.countDataRows(csvFile);
            if (expectedRows <= 0) {
                expectedRows = 1;
            }

            AnalysisResult result = CsvAnalyzer.analyze(csvFile, jobId, jobDAO, expectedRows);
            markProgress(99);
            jobDAO.saveResult(jobId, result.toSummaryString(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "DONE", 100);
            markIdle();
        } catch (IOException e) {
            jobDAO.saveError(jobId, e.getMessage(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "FAILED", 0);
            markIdle();
        } catch (Exception e) {
            jobDAO.saveError(jobId, "Unexpected error: " + e.getMessage(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "FAILED", 0);
            markIdle();
        } finally {
            PendingJobPromoter.promotePendingJobs(job.getUserId());
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }
    }

    private void markProcessing(int jobId, int initialProgress) {
        status.setState("PROCESSING");
        status.setCurrentJobId(jobId);
        status.setStartedAt(System.currentTimeMillis());
        status.setLastUpdatedAt(System.currentTimeMillis());
        status.setProgress(initialProgress);
    }

    private void markProgress(int progress) {
        status.setProgress(progress);
        status.setLastUpdatedAt(System.currentTimeMillis());
    }

    private void markIdle() {
        status.setState("IDLE");
        status.setCurrentJobId(null);
        status.setProgress(0);
        status.setLastUpdatedAt(System.currentTimeMillis());
    }
}

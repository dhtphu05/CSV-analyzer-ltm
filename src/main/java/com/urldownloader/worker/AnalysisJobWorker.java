package com.urldownloader.worker;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.dao.AnalysisJobDAO;
import com.urldownloader.util.CsvAnalyzer;
import com.urldownloader.util.CsvDownloader;
import com.urldownloader.util.AnalysisResult;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;

public class AnalysisJobWorker implements Runnable {

    private final AnalysisJobDAO jobDAO = new AnalysisJobDAO();

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                AnalysisJob job = JobQueueManager.getInstance().take();
                processJob(job);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void processJob(AnalysisJob job) {
        int jobId = job.getId();
        File csvFile = null;
        try {
            jobDAO.updateStatusAndProgress(jobId, "DOWNLOADING", 0);
            csvFile = CsvDownloader.download(job.getUrl(), jobId, jobDAO);
            long expectedRows = CsvAnalyzer.countDataRows(csvFile);
            if (expectedRows <= 0) {
                expectedRows = 1;
            }

            AnalysisResult result = CsvAnalyzer.analyze(csvFile, jobId, jobDAO, expectedRows);
            jobDAO.saveResult(jobId, result.toSummaryString(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "DONE", 100);
        } catch (IOException e) {
            jobDAO.saveError(jobId, e.getMessage(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "FAILED", 0);
        } catch (Exception e) {
            jobDAO.saveError(jobId, "Unexpected error: " + e.getMessage(), new Timestamp(System.currentTimeMillis()));
            jobDAO.updateStatusAndProgress(jobId, "FAILED", 0);
        } finally {
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }
    }
}

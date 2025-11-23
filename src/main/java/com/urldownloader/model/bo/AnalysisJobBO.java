package com.urldownloader.model.bo;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.dao.AnalysisJobDAO;
import java.sql.Timestamp;
import java.util.List;

public class AnalysisJobBO {

    private final AnalysisJobDAO jobDAO = new AnalysisJobDAO();

    public AnalysisJob createJob(int userId, String url) {
        AnalysisJob job = new AnalysisJob();
        job.setUserId(userId);
        job.setUrl(url);
        job.setStatus("PENDING");
        job.setProgress(0);
        job.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        jobDAO.create(job);
        return job;
    }

    public List<AnalysisJob> getJobsByUser(int userId) {
        return jobDAO.findByUser(userId);
    }

    public AnalysisJob getJobDetail(int id, int userId) {
        AnalysisJob job = jobDAO.findById(id);
        if (job != null && job.getUserId() == userId) {
            return job;
        }
        return null;
    }
}

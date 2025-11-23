package com.urldownloader.model.bo;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.dao.AnalysisJobDAO;
import com.urldownloader.worker.JobQueue;
import java.sql.Timestamp;
import java.util.List;

public class AnalysisJobBO {

    private static final int MAX_ACTIVE_JOBS = 3;
    private final AnalysisJobDAO jobDAO = new AnalysisJobDAO();

    public AnalysisJob createJobWithLimit(int userId, String url) {
        int active = jobDAO.countActiveJobsByUser(userId);

        AnalysisJob job = new AnalysisJob();
        job.setUserId(userId);
        job.setUrl(url);
        job.setStatus("PENDING");
        job.setProgress(0);
        job.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        int id = jobDAO.create(job);
        AnalysisJob created = id > 0 ? jobDAO.findById(id) : null;

        if (created != null && active < MAX_ACTIVE_JOBS) {
            JobQueue.push(created);
        }
        return created;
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

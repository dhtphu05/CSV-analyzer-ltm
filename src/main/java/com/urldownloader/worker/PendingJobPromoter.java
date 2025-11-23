package com.urldownloader.worker;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.model.dao.AnalysisJobDAO;
import java.util.List;

public final class PendingJobPromoter {

    private static final int MAX_ACTIVE = 3;
    private static final AnalysisJobDAO JOB_DAO = new AnalysisJobDAO();

    private PendingJobPromoter() {
    }

    public static void promotePendingJobs(int userId) {
        int active = JOB_DAO.countActiveJobsByUser(userId);
        while (active < MAX_ACTIVE) {
            List<AnalysisJob> pending = JOB_DAO.getPendingJobsByUser(userId);
            if (pending.isEmpty()) {
                break;
            }
            AnalysisJob job = pending.get(0);
            JobQueue.push(job);
            active++;
        }
    }
}

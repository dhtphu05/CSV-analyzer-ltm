package com.urldownloader.model.dao;

import com.urldownloader.model.bean.AnalysisJob;
import com.urldownloader.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AnalysisJobDAO {

    public int create(AnalysisJob job) {
        String sql = "INSERT INTO analysis_jobs(user_id, url, status, progress, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, job.getUserId());
            ps.setString(2, job.getUrl());
            ps.setString(3, job.getStatus());
            ps.setInt(4, job.getProgress());
            ps.setTimestamp(5, job.getCreatedAt());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        job.setId(keys.getInt(1));
                    }
                }
                return job.getId();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public AnalysisJob findById(int id) {
        String sql = "SELECT * FROM analysis_jobs WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<AnalysisJob> findByUser(int userId) {
        List<AnalysisJob> jobs = new ArrayList<>();
        String sql = "SELECT * FROM analysis_jobs WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public void updateStatusAndProgress(int id, String status, int progress) {
        String sql = "UPDATE analysis_jobs SET status = ?, progress = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, progress);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveResult(int id, String resultSummary, Timestamp finishedAt) {
        String sql = "UPDATE analysis_jobs SET result_summary = ?, finished_at = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, resultSummary);
            ps.setTimestamp(2, finishedAt);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveError(int id, String errorMessage, Timestamp finishedAt) {
        String sql = "UPDATE analysis_jobs SET error_message = ?, finished_at = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, errorMessage);
            ps.setTimestamp(2, finishedAt);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int countActiveJobsByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM analysis_jobs WHERE user_id = ? AND status IN ('DOWNLOADING','PROCESSING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<AnalysisJob> getPendingJobsByUser(int userId) {
        List<AnalysisJob> pending = new ArrayList<>();
        String sql = "SELECT * FROM analysis_jobs WHERE user_id = ? AND status = 'PENDING' ORDER BY created_at ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pending.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pending;
    }

    public void updateStatus(int jobId, String status) {
        String sql = "UPDATE analysis_jobs SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, jobId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private AnalysisJob mapRow(ResultSet rs) throws SQLException {
        AnalysisJob job = new AnalysisJob();
        job.setId(rs.getInt("id"));
        job.setUserId(rs.getInt("user_id"));
        job.setUrl(rs.getString("url"));
        job.setStatus(rs.getString("status"));
        job.setProgress(rs.getInt("progress"));
        job.setCreatedAt(rs.getTimestamp("created_at"));
        job.setFinishedAt(rs.getTimestamp("finished_at"));
        job.setResultSummary(rs.getString("result_summary"));
        job.setErrorMessage(rs.getString("error_message"));
        return job;
    }
}

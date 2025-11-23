package com.urldownloader.util;

import com.urldownloader.model.dao.AnalysisJobDAO;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class CsvDownloader {

    private CsvDownloader() {
    }

    public static File download(String urlString, int jobId, AnalysisJobDAO jobDAO) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        File tempDir = new File(System.getProperty("java.io.tmpdir"), "urldownloader");
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }
        File outFile = new File(tempDir, "job_" + jobId + ".csv");

        long contentLength = conn.getContentLengthLong();
        if (contentLength < 0) {
            contentLength = -1;
        }

        try (InputStream in = new BufferedInputStream(conn.getInputStream());
             FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[64 * 1024];
            long downloaded = 0;
            int lastPercent = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
                downloaded += read;
                if (contentLength > 0 && jobDAO != null) {
                    int percent = (int) Math.min(30, (downloaded * 30) / contentLength);
                    if (percent > lastPercent) {
                        jobDAO.updateStatusAndProgress(jobId, "DOWNLOADING", percent);
                        lastPercent = percent;
                    }
                }
            }
            if (jobDAO != null && lastPercent < 30) {
                jobDAO.updateStatusAndProgress(jobId, "DOWNLOADING", 30);
            }
        } finally {
            conn.disconnect();
        }
        return outFile;
    }
}

package utils;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

public class ReportUtils {

    /**
     * Find the newest file ending with ext under dirPath (recursive).
     * Waits up to waitSeconds for a suitable file to appear (polls every 1s).
     *
     * A "suitable" file must:
     *  - end with the given extension (case-insensitive)
     *  - be non-empty and exceed minBytes
     *
     * Returns absolute path or null if not found within timeout.
     */
    public static String getLatestReportFile(String dirPath, final String ext, int waitSeconds, long minBytes) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(Math.max(1, waitSeconds));
        while (System.nanoTime() <= deadline) {
            String found = findNewest(dirPath, ext, minBytes);
            if (found != null) return found;
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        // final one-shot attempt
        return findNewest(dirPath, ext, minBytes);
    }

    private static String findNewest(String dirPath, final String ext, long minBytes) {
        File root = new File(dirPath);
        if (!root.exists() || !root.isDirectory()) return null;

        File[] files = listFilesRecursive(root, ext);
        if (files == null || files.length == 0) return null;

        // filter by size > minBytes and lastModified > 0
        File[] candidates = Arrays.stream(files)
                .filter(f -> f.isFile() && f.length() >= minBytes)
                .toArray(File[]::new);

        if (candidates.length == 0) return null;

        Arrays.sort(candidates, Comparator.comparingLong(File::lastModified).reversed());
        return candidates[0].getAbsolutePath();
    }

    private static File[] listFilesRecursive(File dir, final String ext) {
        if (dir == null || !dir.exists()) return new File[0];
        return dir.listFiles(file -> {
            if (file.isDirectory()) return true; // recurse
            String name = file.getName().toLowerCase();
            return name.endsWith(ext.toLowerCase());
        });
    }

    // convenience wrapper with sane defaults: wait 30s, min 5KB
    public static String getLatestReportFile(String dirPath, String ext) {
        return getLatestReportFile(dirPath, ext, 30, 5 * 1024);
    }
}
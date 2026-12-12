package compression;

import filesystem.FileNode;
import filesystem.FolderTree;
import service.ProgressListener;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;

public class FrequencyCounter {
    private final long[] frequency = new long[256];
    private final FolderTree folderTree;
    private final ProgressListener listener;
    private long totalBytes;
    private long processedBytes;
    public FrequencyCounter(FolderTree folderTree, ProgressListener listener) {
        this.folderTree = folderTree;
        this.listener = listener;
    }
    public void countFrequencies() throws IOException {
        totalBytes = calculateTotalSize(folderTree.getRoot());
        countDirectory(folderTree.getRoot());
    }
    private long calculateTotalSize(FileNode node) {
        long total = 0;
        for (FileNode child : node.getChildren()) {
            if (child.isDirectory()) {
                total = Math.addExact(
                        total,
                        calculateTotalSize(child)
                );
            } else {
                total = Math.addExact(total, child.getFileSize());
            }
        }
        return total;
    }
    private void countDirectory(FileNode directory) throws IOException {
        for (FileNode child : directory.getChildren()) {
            if (child.isDirectory()) {
                countDirectory(child);
            } else {
                processFile(child);
            }
        }
    }
    private void processFile(FileNode file) throws IOException {
        try (BufferedInputStream input = new BufferedInputStream(
                Files.newInputStream(file.getPath()))) {
            int value;
            while ((value = input.read()) != -1) {
                frequency[value]++;
                processedBytes++;
                if (listener != null && processedBytes % 1_048_576 == 0) {
                    int percentage = totalBytes == 0 ? 100 : (int) (processedBytes * 100.0 / totalBytes);
                    listener.onProgress(
                            Math.min(percentage, 100),
                            "Scanning: " + file.getName()
                    );
                }
            }
        }
    }
    public long[] getFrequencies() {
        return frequency.clone();
    }
}
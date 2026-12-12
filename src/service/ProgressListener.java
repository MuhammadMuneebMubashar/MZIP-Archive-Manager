package service;

@FunctionalInterface
public interface ProgressListener {
    void onProgress(int percentage, String currentTask);
}
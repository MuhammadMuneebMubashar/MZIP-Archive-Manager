package archieve;

public class ArchieveEntry {

    private final String relativePath;
    private final boolean directory;
    private final long fileSize;
    private final long lastModified;
    public ArchieveEntry(String relativePath, boolean directory, long fileSize, long lastModified) {
        this.relativePath = relativePath;
        this.directory = directory;
        this.fileSize = fileSize;
        this.lastModified = lastModified;
    }
    public String getRelativePath() {
        return relativePath;
    }
    public boolean isDirectory() {
        return directory;
    }
    public long getFileSize() {
        return fileSize;
    }
    public long getLastModified() {
        return lastModified;
    }
}
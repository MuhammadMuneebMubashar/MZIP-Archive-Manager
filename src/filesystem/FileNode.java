package filesystem;

import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;

public class FileNode {

    private final String name;
    private final Path path;
    private final boolean directory;
    private final List<FileNode> children = new ArrayList<>();

    private Path relativePath;
    private long fileSize;
    private String fileType;
    private FileTime lastModified;

    public FileNode(String name, Path path, boolean directory) {
        if (name == null || name.isBlank() || path == null) {
            throw new IllegalArgumentException("Invalid file node");
        }
        this.name = name;
        this.path = path.toAbsolutePath().normalize();
        this.directory = directory;
    }
    public String getName() {
        return name;
    }
    public Path getPath() {
        return path;
    }
    public boolean isDirectory() {
        return directory;
    }
    public List<FileNode> getChildren() {
        return children;
    }
    public void addChild(FileNode child) {
        if (!directory || child == null) {
            throw new IllegalArgumentException("Invalid child");
        }
        if (children.contains(child)) {
            throw new IllegalArgumentException("Duplicate child");
        }
        children.add(child);
    }
    public Path getRelativePath() {
        return relativePath;
    }
    public void setRelativePath(Path relativePath) {
        this.relativePath = relativePath;
    }
    public long getFileSize() {
        return fileSize;
    }
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    public String getFileType() {
        return fileType;
    }
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    public FileTime getLastModified() {
        return lastModified;
    }
    public void setLastModified(FileTime lastModified) {
        this.lastModified = lastModified;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileNode fileNode = (FileNode) o;
        return getPath().equals(fileNode.path);
    }
}
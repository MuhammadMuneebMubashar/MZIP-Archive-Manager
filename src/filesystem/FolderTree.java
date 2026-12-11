package filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FolderTree {

    private FileNode root;
    private final MantainedPaths maintainedPaths = new MantainedPaths();
    public FolderTree(FileNode root) {
        setRoot(root);
    }
    public FileNode getRoot() {
        return root;
    }
    public void setRoot(FileNode root) {
        if (root == null || !root.isDirectory()) {
            throw new IllegalArgumentException("Root must be a directory");
        }
        this.root = root;
        maintainedPaths.clear();
        maintainedPaths.addMaintainedPath(root.getPath(), root);
    }
    public void addChild(FileNode child) {
        if (child == null || child.getPath().getParent() == null) {
            throw new IllegalArgumentException("Invalid child");
        }
        FileNode parent = maintainedPaths.getPathFileNode(
                child.getPath().getParent());
        if (parent == null) {
            throw new IllegalArgumentException("Parent directory not registered: " + child.getPath());
        }
        parent.addChild(child);
        if (child.isDirectory()) {
            maintainedPaths.addMaintainedPath(child.getPath(), child);
        }
    }
    public void prepareFileMetadata() throws IOException {
        prepareMetadata(root);
    }
    private void prepareMetadata(FileNode node) throws IOException {
        for (FileNode child : node.getChildren()) {
            Path path = child.getPath();
            child.setRelativePath(root.getPath().relativize(path));
            child.setLastModified(Files.getLastModifiedTime(path));
            if (child.isDirectory()) {
                child.setFileType("DIRECTORY");
                child.setFileSize(0);
                prepareMetadata(child);
            } else {
                String type = Files.probeContentType(path);
                child.setFileType(type == null ? "UNKNOWN" : type);
                child.setFileSize(Files.size(path));
            }
        }
        node.setRelativePath(root.getPath().relativize(node.getPath()));
        node.setLastModified(Files.getLastModifiedTime(node.getPath()));
        node.setFileType("DIRECTORY");
        node.setFileSize(0);
    }
    public void displayTree() {
        System.out.println("[DIR] " + root.getName());
        displayNode(root, "");
    }
    private void displayNode(FileNode node, String prefix) {
        for (int i = 0; i < node.getChildren().size(); i++) {
            FileNode child = node.getChildren().get(i);
            boolean last = i == node.getChildren().size() - 1;
            System.out.println(
                    prefix + (last ? "└── " : "├── ") + (child.isDirectory() ? "[DIR] " : "[FILE] ")
                            + child.getName());
            if (child.isDirectory()) {
                displayNode(child, prefix + (last ? "    " : "│   "));
            }
        }
    }
}
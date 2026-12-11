package filesystem;


import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class MantainedPaths {
    private final Map<Path, FileNode> maintainedPaths = new HashMap<>();
    public void clear() {
        maintainedPaths.clear();
    }
    public void addMaintainedPath(Path path, FileNode node) {

        if (node == null || !node.isDirectory()) {
            throw new IllegalArgumentException(
                    "Only directories can be registered"
            );
        }
        Path normalized = path.toAbsolutePath().normalize();
        if (maintainedPaths.containsKey(normalized)) {
            throw new IllegalArgumentException("Duplicate directory path");
        }
        maintainedPaths.put(normalized, node);
    }
    public FileNode getPathFileNode(Path path) {
        if (path == null) return null;
        return maintainedPaths.getOrDefault(path, null);
    }
}
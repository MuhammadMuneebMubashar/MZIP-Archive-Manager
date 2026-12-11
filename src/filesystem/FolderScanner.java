package filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FolderScanner {
    public FolderTree scan(Path source) throws IOException {
        source = source.toAbsolutePath().normalize();
        if (!Files.isDirectory(source)) {
            throw new IOException("Source folder does not exist");
        }
        FileNode root = new FileNode(source.getFileName().toString(), source, true);
        FolderTree tree = new FolderTree(root);
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                if (path.equals(source)) {
                    continue;
                }
                if (Files.isSymbolicLink(path)) {
                    throw new IOException(
                            "Symbolic links are not supported: " + path
                    );
                }
                tree.addChild(new FileNode(path.getFileName().toString(), path, Files.isDirectory(path)
                ));
            }
        }
        tree.prepareFileMetadata();
        return tree;
    }
}
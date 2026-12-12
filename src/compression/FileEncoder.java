package compression;

import filesystem.FileNode;
import filesystem.FolderTree;
import io.BitWriter;
import service.ProgressListener;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;

public class FileEncoder {

    private final FolderTree folderTree;
    private final String[] codes;
    private final BitWriter bitWriter;
    private final ProgressListener listener;

    private long totalBytes;
    private long processedBytes;

    public FileEncoder(
            FolderTree folderTree,
            String[] codes,
            BitWriter bitWriter,
            ProgressListener listener
    ) {
        this.folderTree = folderTree;
        this.codes = codes;
        this.bitWriter = bitWriter;
        this.listener = listener;
    }

    public void encodeFiles() throws IOException {

        totalBytes = calculateTotalSize(folderTree.getRoot());

        encodeDirectory(folderTree.getRoot());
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

    private void encodeDirectory(FileNode directory) throws IOException {

        for (FileNode child : directory.getChildren()) {

            if (child.isDirectory()) {
                encodeDirectory(child);
            } else {
                encodeFile(child);
            }
        }
    }

    private void encodeFile(FileNode file) throws IOException {

        try (BufferedInputStream input = new BufferedInputStream(
                Files.newInputStream(file.getPath()))) {

            int value;

            while ((value = input.read()) != -1) {

                String code = codes[value];

                if (code == null) {
                    throw new IOException(
                            "Missing Huffman code for byte: " + value
                    );
                }

                bitWriter.writeCode(code);
                processedBytes++;

                if (listener != null && processedBytes % 1_048_576 == 0) {

                    int percentage = totalBytes == 0
                            ? 100
                            : (int) (processedBytes * 100.0 / totalBytes);

                    listener.onProgress(
                            Math.min(percentage, 100),
                            "Encoding: " + file.getName()
                    );
                }
            }
        }
    }
}
package decompression;

import archieve.ArchieveEntry;
import huffman.HuffmanNode;
import huffman.HuffmanTreeBuilder;
import io.BitReader;
import service.ProgressListener;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;

public class ArchiveDecompressor {

    private static final int MAGIC = 0x4D5A4950;
    private static final int VERSION = 1;

    private final ProgressListener listener;

    public ArchiveDecompressor(ProgressListener listener) {
        this.listener = listener;
    }

    public void decompress(Path archivePath, Path destination)
            throws IOException {

        destination = destination.toAbsolutePath().normalize();

        if (!Files.isDirectory(destination)) {
            throw new IOException("Destination directory does not exist");
        }

        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(
                        Files.newInputStream(archivePath)))) {

            if (input.readInt() != MAGIC) {
                throw new IOException("Invalid MZIP archive");
            }

            if (input.readInt() != VERSION) {
                throw new IOException("Unsupported archive version");
            }

            String rootName = input.readUTF();

            if (rootName.isBlank()
                    || rootName.equals(".")
                    || rootName.equals("..")
                    || rootName.contains("/")
                    || rootName.contains("\\")
                    || Path.of(rootName).isAbsolute()) {

                throw new IOException("Invalid archive root name");
            }

            Path outputRoot = destination.resolve(rootName).normalize();

            if (!outputRoot.startsWith(destination)
                    || outputRoot.equals(destination)) {

                throw new IOException("Unsafe archive root");
            }

            int entryCount = input.readInt();

            if (entryCount < 1 || entryCount > 1_000_000) {
                throw new IOException("Invalid archive entry count");
            }

            List<ArchieveEntry> entries = new ArrayList<>();

            for (int i = 0; i < entryCount; i++) {

                boolean directory = input.readBoolean();
                String relativePath = input.readUTF();
                long fileSize = input.readLong();
                long lastModified = input.readLong();

                if (fileSize < 0) {
                    throw new IOException("Invalid file size");
                }

                entries.add(new ArchieveEntry(
                        relativePath,
                        directory,
                        fileSize,
                        lastModified
                ));
            }

            if (!entries.get(0).isDirectory()
                    || !entries.get(0).getRelativePath().equals(".")) {

                throw new IOException("Invalid root metadata");
            }

            long[] frequencies = new long[256];
            long totalBytes = 0;

            for (int i = 0; i < 256; i++) {

                frequencies[i] = input.readLong();

                if (frequencies[i] < 0) {
                    throw new IOException("Invalid frequency table");
                }

                totalBytes = Math.addExact(
                        totalBytes,
                        frequencies[i]
                );
            }

            long totalBits = input.readLong();

            if (totalBits < 0) {
                throw new IOException("Invalid bit count");
            }

            HuffmanNode root = new HuffmanTreeBuilder()
                    .buildHuffmanTree(frequencies);

            long expectedBits = 0;

            if (root != null) {

                String[] codes = new huffman
                        .HuffmanCodeGenerator().generateCodes(root);

                for (int i = 0; i < 256; i++) {

                    if (frequencies[i] > 0) {

                        expectedBits = Math.addExact(
                                expectedBits,
                                Math.multiplyExact(
                                        frequencies[i],
                                        (long) codes[i].length()
                                )
                        );
                    }
                }
            }

            if (totalBits != expectedBits) {
                throw new IOException(
                        "Archive bit count is inconsistent"
                );
            }

            List<Path> outputPaths = new ArrayList<>();

            long totalFileBytes = 0;
            int directories = 0;
            int files = 0;

            for (int i = 0; i < entries.size(); i++) {

                ArchieveEntry entry = entries.get(i);

                Path relative = Path.of(
                        entry.getRelativePath()
                                .replace('/', File.separatorChar)
                ).normalize();

                if (relative.isAbsolute() || relative.startsWith("..")) {
                    throw new IOException("Unsafe archive path");
                }

                if (i == 0 && !relative.toString().equals(".")) {
                    throw new IOException("Invalid root entry");
                }

                if (i > 0 && relative.toString().equals(".")) {
                    throw new IOException("Unexpected root entry");
                }

                Path outputPath = outputRoot.resolve(relative).normalize();

                if (!outputPath.startsWith(outputRoot)) {
                    throw new IOException("Invalid archive path");
                }

                outputPaths.add(outputPath);

                if (entry.isDirectory()) {
                    directories++;
                } else {

                    if (entry.getFileSize() == 0 && root == null) {
                        // Empty files are valid in an empty archive.
                    }

                    totalFileBytes = Math.addExact(
                            totalFileBytes,
                            entry.getFileSize()
                    );

                    files++;
                }
            }

            if (totalFileBytes != totalBytes) {
                throw new IOException(
                        "Archive file sizes do not match frequencies"
                );
            }

            // Create directories and ensure parent directories exist.
            for (int i = 0; i < entries.size(); i++) {

                ArchieveEntry entry = entries.get(i);
                Path outputPath = outputPaths.get(i);

                if (entry.isDirectory()) {
                    Files.createDirectories(outputPath);
                } else {
                    Files.createDirectories(outputPath.getParent());
                }
            }

            if (listener != null) {
                listener.onProgress(5, "Restoring files...");
            }

            BitReader bitReader = new BitReader(input);

            long bitsRead = 0;
            long processedBytes = 0;

            for (int i = 0; i < entries.size(); i++) {

                ArchieveEntry entry = entries.get(i);

                if (entry.isDirectory()) {
                    continue;
                }

                Path outputPath = outputPaths.get(i);

                try (OutputStream output = new BufferedOutputStream(
                        Files.newOutputStream(outputPath))) {

                    for (long j = 0; j < entry.getFileSize(); j++) {

                        if (root == null) {
                            throw new IOException("Missing Huffman tree");
                        }

                        HuffmanNode current = root;

                        if (root.isLeaf()) {

                            if (bitsRead >= totalBits) {
                                throw new IOException("Not enough encoded bits");
                            }

                            bitReader.readBit();
                            bitsRead++;

                        } else {

                            while (!current.isLeaf()) {

                                if (bitsRead >= totalBits) {
                                    throw new IOException(
                                            "Not enough encoded bits"
                                    );
                                }

                                int bit = bitReader.readBit();
                                bitsRead++;

                                current = bit == 0
                                        ? current.getLeft()
                                        : current.getRight();
                            }
                        }

                        output.write(current.getValue());
                        processedBytes++;

                        if (listener != null
                                && processedBytes % 1_048_576 == 0) {

                            int percentage = totalFileBytes == 0
                                    ? 100
                                    : (int) (
                                    processedBytes * 100.0
                                            / totalFileBytes
                            );

                            listener.onProgress(
                                    Math.min(percentage, 100),
                                    "Extracting: " + entry.getRelativePath()
                            );
                        }
                    }
                }

                Files.setLastModifiedTime(
                        outputPath,
                        FileTime.fromMillis(entry.getLastModified())
                );
            }

            if (bitsRead != totalBits) {
                throw new IOException(
                        "Decoded bit count does not match archive"
                );
            }

            // Restore directory timestamps after their children.
            for (int i = entries.size() - 1; i >= 0; i--) {

                ArchieveEntry entry = entries.get(i);

                if (entry.isDirectory()) {

                    Files.setLastModifiedTime(
                            outputPaths.get(i),
                            FileTime.fromMillis(entry.getLastModified())
                    );
                }
            }

            if (listener != null) {
                listener.onProgress(100, "Extraction completed.");
            }
        }
    }
}
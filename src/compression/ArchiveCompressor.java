package compression;

import archieve.ArchieveEntry;
import filesystem.FileNode;
import filesystem.FolderTree;
import huffman.*;
import io.BitWriter;
import service.ProgressListener;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ArchiveCompressor {

    private static final int MAGIC = 0x4D5A4950;
    private static final int VERSION = 1;

    private final FolderTree folderTree;
    private final Path rootPath;
    private final ProgressListener listener;

    private final List<ArchieveEntry> entries = new ArrayList<>();

    public ArchiveCompressor(
            FolderTree folderTree,
            Path rootPath,
            ProgressListener listener
    ) {
        this.folderTree = folderTree;
        this.rootPath = rootPath.toAbsolutePath().normalize();
        this.listener = listener;
    }

    public void compress(Path archivePath) throws IOException {

        archivePath = archivePath.toAbsolutePath().normalize();

        if (archivePath.startsWith(rootPath)) {
            throw new IOException(
                    "The output archive must be outside the source folder"
            );
        }

        Files.createDirectories(archivePath.getParent());

        entries.clear();

        collectEntries(folderTree.getRoot());

        if (listener != null) {
            listener.onProgress(0, "Counting byte frequencies...");
        }

        FrequencyCounter counter = new FrequencyCounter(
                folderTree,
                listener
        );

        counter.countFrequencies();

        long[] frequencies = counter.getFrequencies();

        if (listener != null) {
            listener.onProgress(20, "Building Huffman tree...");
        }

        HuffmanNode root = new HuffmanTreeBuilder()
                .buildHuffmanTree(frequencies);

        String[] codes = new HuffmanCodeGenerator()
                .generateCodes(root);

        long totalBits = 0;

        for (int i = 0; i < 256; i++) {

            if (frequencies[i] > 0) {

                totalBits = Math.addExact(
                        totalBits,
                        Math.multiplyExact(
                                frequencies[i],
                                (long) codes[i].length()
                        )
                );
            }
        }

        Path temporaryArchive = archivePath.resolveSibling(
                archivePath.getFileName() + ".tmp"
        );

        try {
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(
                            Files.newOutputStream(temporaryArchive)))) {

                output.writeInt(MAGIC);
                output.writeInt(VERSION);

                output.writeUTF(folderTree.getRoot().getName());

                output.writeInt(entries.size());

                for (ArchieveEntry entry : entries) {

                    output.writeBoolean(entry.isDirectory());
                    output.writeUTF(entry.getRelativePath());
                    output.writeLong(entry.getFileSize());
                    output.writeLong(entry.getLastModified());
                }

                for (long frequency : frequencies) {
                    output.writeLong(frequency);
                }

                output.writeLong(totalBits);

                if (listener != null) {
                    listener.onProgress(25, "Encoding files...");
                }

                BitWriter bitWriter = new BitWriter(output);

                FileEncoder encoder = new FileEncoder(
                        folderTree,
                        codes,
                        bitWriter,
                        listener
                );

                encoder.encodeFiles();

                bitWriter.flush();
            }

            try {
                Files.move(
                        temporaryArchive,
                        archivePath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(
                        temporaryArchive,
                        archivePath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (Exception ex) {

            Files.deleteIfExists(temporaryArchive);
            throw ex;
        }

        if (listener != null) {
            listener.onProgress(100, "Compression completed.");
        }
    }

    private void collectEntries(FileNode node) throws IOException {

        Path relative = rootPath.relativize(
                node.getPath().toAbsolutePath().normalize()
        );

        String relativePath = relative.toString().replace('\\', '/');

        if (relativePath.isEmpty()) {
            relativePath = ".";
        }

        long size = node.isDirectory()
                ? 0L
                : Files.size(node.getPath());

        long modified = Files.getLastModifiedTime(
                node.getPath()
        ).toMillis();

        entries.add(new ArchieveEntry(
                relativePath,
                node.isDirectory(),
                size,
                modified
        ));

        for (FileNode child : node.getChildren()) {
            collectEntries(child);
        }
    }
}
package service;

import filesystem.FolderScanner;
import filesystem.FolderTree;
import compression.ArchiveCompressor;
import decompression.ArchiveDecompressor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ZipArchieveService implements ArchieveService {

    @Override
    public CompressionResult compress(
            Path sourceFolder,
            Path outputArchive,
            ProgressListener listener
    ) throws Exception {

        long start = System.currentTimeMillis();

        sourceFolder = sourceFolder.toAbsolutePath().normalize();
        outputArchive = outputArchive.toAbsolutePath().normalize();

        if (!Files.isDirectory(sourceFolder)) {
            throw new IOException("Source folder does not exist");
        }

        if (!outputArchive.getFileName().toString()
                .toLowerCase().endsWith(".mzip")) {
            throw new IOException("Archive filename must end with .mzip");
        }

        if (listener != null) {
            listener.onProgress(0, "Scanning source folder...");
        }

        FolderScanner scanner = new FolderScanner();

        FolderTree tree = scanner.scan(sourceFolder);

        long originalSize = calculateFolderSize(sourceFolder);
        int fileCount = countFiles(sourceFolder);

        if (listener != null) {
            listener.onProgress(5, "Preparing compression...");
        }

        ArchiveCompressor compressor = new ArchiveCompressor(
                tree,
                sourceFolder,
                listener
        );

        compressor.compress(outputArchive);

        long compressedSize = Files.size(outputArchive);
        long elapsed = System.currentTimeMillis() - start;

        return new CompressionResult(
                outputArchive,
                originalSize,
                compressedSize,
                fileCount,
                elapsed
        );
    }

    @Override
    public ExtractionResult extract(
            Path archiveFile,
            Path destinationFolder,
            ProgressListener listener
    ) throws Exception {

        long start = System.currentTimeMillis();

        if (!Files.isRegularFile(archiveFile)) {
            throw new IOException("Archive does not exist");
        }

        if (!Files.isDirectory(destinationFolder)) {
            throw new IOException("Destination folder does not exist");
        }

        if (listener != null) {
            listener.onProgress(0, "Preparing extraction...");
        }

        ArchiveDecompressor decompressor = new ArchiveDecompressor(listener);

        decompressor.decompress(archiveFile, destinationFolder);

        long elapsed = System.currentTimeMillis() - start;

        // The current archive format stores the original root name
        // in its header, so the extracted root is the archive's root folder.
        // The decompressor creates that directory inside destinationFolder.

        return new ExtractionResult(
                destinationFolder,
                -1,
                -1,
                elapsed
        );
    }

    private long calculateFolderSize(Path folder) throws IOException {

        try (var paths = Files.walk(folder)) {

            long total = 0;

            for (Path path : paths.toList()) {

                if (Files.isRegularFile(path)) {
                    total = Math.addExact(total, Files.size(path));
                }
            }

            return total;
        }
    }

    private int countFiles(Path folder) throws IOException {

        try (var paths = Files.walk(folder)) {

            return (int) paths
                    .filter(Files::isRegularFile)
                    .count();
        }
    }
}
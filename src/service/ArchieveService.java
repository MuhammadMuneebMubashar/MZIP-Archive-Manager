package service;

import java.nio.file.Path;

public interface ArchieveService {

    CompressionResult compress(
            Path sourceFolder,
            Path outputArchive,
            ProgressListener listener
    ) throws Exception;

    ExtractionResult extract(
            Path archiveFile,
            Path destinationFolder,
            ProgressListener listener
    ) throws Exception;
}
package service;

import java.nio.file.Path;

public record ExtractionResult(
        Path destination,
        int filesExtracted,
        int directoriesCreated,
        long elapsedMillis
) {
}
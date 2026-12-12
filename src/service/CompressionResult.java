package com.muneeb.mzip.service;

import java.nio.file.Path;

public record CompressionResult(
        Path archivePath,
        long originalSize,
        long compressedSize,
        int filesProcessed,
        long elapsedMillis
) {
    public long savedBytes() {
        return originalSize - compressedSize;
    }

    public double savedPercentage() {
        if (originalSize == 0) return 0;
        return savedBytes() * 100.0 / originalSize;
    }

    public double compressionRatio() {
        if (compressedSize == 0) return 0;
        return (double) originalSize / compressedSize;
    }
}
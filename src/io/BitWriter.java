package io;

import java.io.IOException;
import java.io.OutputStream;

public class BitWriter {
    private final OutputStream outputStream;
    private int currentByte = 0;
    private int bitCount = 0;
    public BitWriter(OutputStream outputStream) {
        this.outputStream = outputStream;
    }
    public void writeBit(int bit) throws IOException {
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("Bit must be 0 or 1");
        }
        currentByte = (currentByte << 1) | bit;
        bitCount++;
        if (bitCount == 8) {
            outputStream.write(currentByte);
            currentByte = 0;
            bitCount = 0;
        }
    }
    public void writeCode(String code) throws IOException {
        for (char bit : code.toCharArray()) {
            if (bit != '0' && bit != '1') {
                throw new IllegalArgumentException("Invalid binary code");
            }
            writeBit(bit - '0');
        }
    }
    public void flush() throws IOException {
        if (bitCount > 0) {
            currentByte <<= (8 - bitCount);
            outputStream.write(currentByte);
            currentByte = 0;
            bitCount = 0;
        }
        outputStream.flush();
    }
}
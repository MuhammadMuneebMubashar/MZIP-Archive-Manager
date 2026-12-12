package io;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class BitReader {
    private final InputStream input;
    private int currentByte;
    private int remainingBits;
    public BitReader(InputStream input) {
        this.input = input;
    }
    public int readBit() throws IOException {
        if (remainingBits == 0) {
            currentByte = input.read();
            if (currentByte == -1) {
                throw new EOFException("Unexpected end of compressed data");
            }
            remainingBits = 8;
        }
        int bit = (currentByte >> (remainingBits - 1)) & 1;
        remainingBits--;
        return bit;
    }
}
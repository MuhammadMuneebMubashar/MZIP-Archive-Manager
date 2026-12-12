package huffman;

import java.util.Comparator;
import java.util.PriorityQueue;

public class HuffmanTreeBuilder {
    public HuffmanNode buildHuffmanTree(long[] frequencies) {
        if (frequencies == null || frequencies.length != 256) {
            throw new IllegalArgumentException("Frequency table must contain 256 values");
        }
        PriorityQueue<HuffmanNode> queue = new PriorityQueue<>(Comparator.comparingLong(HuffmanNode::getFrequency));
        for (int value = 0; value < frequencies.length; value++) {
            long frequency = frequencies[value];
            if (frequency < 0) {
                throw new IllegalArgumentException("Negative frequency");
            }
            if (frequency > 0) {
                queue.add(new HuffmanNode(value, frequency));
            }
        }
        if (queue.isEmpty()) {
            return null;
        }
        while (queue.size() > 1) {
            HuffmanNode left = queue.poll();
            HuffmanNode right = queue.poll();
            long combined = Math.addExact(
                    left.getFrequency(),
                    right.getFrequency()
            );
            HuffmanNode parent = new HuffmanNode(-1, combined);
            parent.setLeft(left);
            parent.setRight(right);
            queue.add(parent);
        }
        return queue.poll();
    }
}
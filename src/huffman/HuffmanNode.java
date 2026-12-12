package huffman;

public class HuffmanNode {
    private final int value;
    private final long frequency;
    private HuffmanNode left;
    private HuffmanNode right;
    public HuffmanNode(int value, long frequency) {
        if (value < -1 || value > 255 || frequency < 0) {
            throw new IllegalArgumentException("Invalid Huffman node");
        }
        this.value = value;
        this.frequency = frequency;
    }
    public int getValue() {
        return value;
    }
    public long getFrequency() {
        return frequency;
    }
    public HuffmanNode getLeft() {
        return left;
    }
    public void setLeft(HuffmanNode left) {
        if (left == null) throw new IllegalArgumentException();
        this.left = left;
    }
    public HuffmanNode getRight() {
        return right;
    }
    public void setRight(HuffmanNode right) {
        if (right == null) throw new IllegalArgumentException();
        this.right = right;
    }
    public boolean isLeaf() {
        return left == null && right == null;
    }
}
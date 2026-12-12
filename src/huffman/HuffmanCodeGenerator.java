package huffman;

public class HuffmanCodeGenerator {
    private final String[] codes = new String[256];
    public String[] generateCodes(HuffmanNode root) {
        if (root == null) {
            return codes.clone();
        }
        if (root.isLeaf()) {
            codes[root.getValue()] = "0";
            return codes.clone();
        }
        generateRecursive(root, "");
        return codes.clone();
    }
    private void generateRecursive(HuffmanNode node, String code) {
        if (node.isLeaf()) {
            codes[node.getValue()] = code;
            return;
        }
        generateRecursive(node.getLeft(), code + "0");
        generateRecursive(node.getRight(), code + "1");
    }
}
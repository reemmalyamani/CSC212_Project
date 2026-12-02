public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int size;

    public BST() {
        root = null;
        current = null;
        size = 0;
    }

    public boolean empty() {
        return root == null;
    }

    public int size() {
        return size;
    }

    public boolean findKey(K key) {
        BSTNode<K, T> p = root;

        while (p != null) {
            int comp = key.compareTo(p.key);

            if (comp == 0) {
                current = p;
                return true;
            } else if (comp < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }

        return false;
    }

    public T retrieve() {
        return current.data;
    }

    public boolean insert(K key, T data) {
        if (root == null) {
            root = new BSTNode<K, T>(key, data);
            current = root;
            size++;
            return true;
        }

        BSTNode<K, T> p = root;
        BSTNode<K, T> parent = null;
        int comp = 0;

        while (p != null) {
            parent = p;
            comp = key.compareTo(p.key);

            if (comp == 0)
                return false;
            else if (comp < 0)
                p = p.left;
            else
                p = p.right;
        }

        BSTNode<K, T> node = new BSTNode<K, T>(key, data);

        if (comp < 0)
            parent.left = node;
        else
            parent.right = node;

        current = node;
        size++;
        return true;
    }

    public boolean removeKey(K key) {
        if (!findKey(key))
            return false;

        root = removeNode(root, key);
        current = null;
        size--;
        return true;
    }

    private BSTNode<K, T> removeNode(BSTNode<K, T> p, K key) {
        if (p == null)
            return null;

        int comp = key.compareTo(p.key);

        if (comp < 0) {
            p.left = removeNode(p.left, key);
        } else if (comp > 0) {
            p.right = removeNode(p.right, key);
        } else {
            // node with no left child
            if (p.left == null)
                return p.right;

            // node with no right child
            if (p.right == null)
                return p.left;

            // node with two children
            BSTNode<K, T> successor = p.right;

            while (successor.left != null)
                successor = successor.left;

            p.key = successor.key;
            p.data = successor.data;
            p.right = removeNode(p.right, successor.key);
        }

        return p;
    }

    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null)
            return;

        inOrder(p.left, result);
        result.insert(p.data);
        inOrder(p.right, result);
    }

    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();

        if (low.compareTo(high) <= 0)
            rangeSearch(root, low, high, result);

        return result;
    }

    private void rangeSearch(BSTNode<K, T> p, K low, K high,
                             LinkedList<T> result) {
        if (p == null)
            return;

        int lowComp = low.compareTo(p.key);
        int highComp = high.compareTo(p.key);

        if (lowComp < 0)
            rangeSearch(p.left, low, high, result);

        if (lowComp <= 0 && highComp >= 0)
            result.insert(p.data);

        if (highComp > 0)
            rangeSearch(p.right, low, high, result);
    }

    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, T> p) {
        if (p == null)
            return 0;

        return 1 + Math.max(height(p.left), height(p.right));
    }

    public int nbKeyComp(K key) {
        BSTNode<K, T> p = root;
        int count = 0;

        while (p != null) {
            count++;
            int comp = key.compareTo(p.key);

            if (comp == 0)
                return count;
            else if (comp < 0)
                p = p.left;
            else
                p = p.right;
        }

        return count;
    }
}

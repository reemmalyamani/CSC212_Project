public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int size;

    //constructor
    public BST() {
        root = current = null;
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
        BSTNode<K, T> q = null;

        while (p != null) {
            q = p;
            int comp = key.compareTo(p.key);

            if (comp == 0) {
                current = p;
                return true;
            } else if (comp < 0)
                p = p.left;
            else
                p = p.right;
        }

        current = q;
        return false;
    }

    public T retrieve() {
        return current.data;
    }

    public boolean insert(K key, T data) {
        BSTNode<K, T> p = root;
        BSTNode<K, T> q = null;
        int comp = 0;

        while (p != null) {
            q = p;
            comp = key.compareTo(p.key);

            if (comp == 0)
                return false;
            else if (comp < 0)
                p = p.left;
            else
                p = p.right;
        }

        BSTNode<K, T> node = new BSTNode<K, T>(key, data);

        if (q == null)
            root = node;
        else if (comp < 0)
            q.left = node;
        else
            q.right = node;

        current = node;
        size++;
        return true;
    }

    public boolean removeKey(K key) {
        if (!findKey(key))
            return false;

        root = removeNode(root, key);
        current = root;
        size--;
        return true;
    }

    private BSTNode<K, T> removeNode(BSTNode<K, T> p, K key) {
        if (p == null)
            return null;

        int comp = key.compareTo(p.key);

        if (comp < 0)
            p.left = removeNode(p.left, key);
        else if (comp > 0)
            p.right = removeNode(p.right, key);
        else {
            //node with no left child
            if (p.left == null)
                return p.right;

            //node with no right child
            if (p.right == null)
                return p.left;

            //node with two children
            BSTNode<K, T> q = p.right;

            while (q.left != null)
                q = q.left;

            p.key = q.key;
            p.data = q.data;
            p.right = removeNode(p.right, q.key);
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
    // Bonus: rebuild using the median of each sorted range.
    public void balance() {
        BSTNode<K, T>[] nodes = (BSTNode<K, T>[]) new BSTNode<?, ?>[size];
        collectNodes(root, nodes, 0);
        root = buildBalanced(nodes, 0, size - 1);
        current = root;
    }

    private int collectNodes(BSTNode<K, T> p, BSTNode<K, T>[] nodes, int index) {
        if (p == null)
            return index;
        index = collectNodes(p.left, nodes, index);
        nodes[index++] = p;
        return collectNodes(p.right, nodes, index);
    }

    private BSTNode<K, T> buildBalanced(BSTNode<K, T>[] nodes, int low, int high) {
        if (low > high)
            return null;
        int mid = low + (high - low) / 2;
        BSTNode<K, T> p = nodes[mid];
        p.left = buildBalanced(nodes, low, mid - 1);
        p.right = buildBalanced(nodes, mid + 1, high);
        return p;
    }
}

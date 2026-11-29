class LFUCache {
    private static class Node {
        int key;
        int value;
        int freq;
        Node prev;
        Node next;

        Node (int key) {
            this.key = key;
        }

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.freq = 1;
        }
    }

    private static class DoublyLinkedList {
        Node head;
        Node tail;
        int size;

        DoublyLinkedList() {
            head = new Node(-1);
            tail = new Node(-1);
            head.next = tail;
            tail.prev = head; 
            size = 0;
        }

        void addFirst(Node node) {
            Node first = head.next;
            head.next = node;
            node.prev = head;
            node.next = first;
            first.prev = node;
            size++;
        }
        
        void remove(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            node.prev = null;
            node.next = null;
            size--;
        }

        Node removeLast() {
            Node last = tail.prev;
            remove(last);
            return last;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    private final Map<Integer, DoublyLinkedList> freq = new HashMap<>();
    private final Map<Integer, Node> map = new HashMap<>();
    private final int capacity;
    private int minFreq;

    public LFUCache(int capacity) {
        this.capacity = capacity;
    }

    public int get(int key) {
        Node node = map.get(key);
        if (node == null) {
            return -1;
        }
        updateFreq(node);
        return node.value;
    }

    public void put(int key, int value) {
        Node node = map.get(key);
        if (node != null) {
            node.value = value;
            updateFreq(node);
            return;
        }
        if (map.size() == capacity) {
            DoublyLinkedList dll = freq.get(minFreq);
            Node removedNode = dll.removeLast();
            map.remove(removedNode.key);
            if (dll.isEmpty()) {
                minFreq++;
            }
        }
        Node newNode = new Node(key, value);
        DoublyLinkedList dll = freq.getOrDefault(1, new DoublyLinkedList());
        dll.addFirst(newNode);
        map.put(key, newNode);
        freq.put(1, dll);
        minFreq = 1;
    }

    private void updateFreq(Node node) {
        DoublyLinkedList dll = freq.get(node.freq);
        dll.remove(node);
        if (node.freq == minFreq && dll.isEmpty()) {
            minFreq++;
        }
        node.freq += 1;
        DoublyLinkedList newDll = freq.getOrDefault(node.freq, new DoublyLinkedList());
        newDll.addFirst(node);
        freq.put(node.freq, newDll);
    }
}
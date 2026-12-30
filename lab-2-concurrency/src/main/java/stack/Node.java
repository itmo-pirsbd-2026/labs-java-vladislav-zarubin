package stack;

final class Node<T> {
    final T value;
    final Node<T> next;

    Node(T value, Node<T> next) {
        this.value = value;
        this.next = next;
    }
}

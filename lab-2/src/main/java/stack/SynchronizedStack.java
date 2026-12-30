package stack;

import java.util.Objects;

public final class SynchronizedStack<T> implements Stack<T> {
    private Node<T> head;

    @Override
    public synchronized void push(T value) {
        Objects.requireNonNull(value);
        Node<T> newHead = new Node<>(value, head);
        head = newHead;
    }

    @Override
    public synchronized T pop() {
        if (head == null) {
            return null;
        }

        Node<T> oldHead = head;
        head = oldHead.next;
        return oldHead.value;
    }

    @Override
    public synchronized T peek() {
        if (head == null) {
            return null;
        }

        return head.value;
    }
}

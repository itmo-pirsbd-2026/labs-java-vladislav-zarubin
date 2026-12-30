package stack;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class TreiberStack<T> implements Stack<T> {
    private final AtomicReference<Node<T>> head = new AtomicReference<>();

    @Override
    public void push(T value) {
        Objects.requireNonNull(value);

        while (true) {
            Node<T> oldHead = head.get();
            Node<T> newHead = new Node<>(value, oldHead);

            if (head.compareAndSet(oldHead, newHead)) {
                return;
            }
        }
    }

    @Override
    public T pop() {
        while (true) {
            Node<T> oldHead = head.get();
            if (oldHead == null) {
                return null;
            }

            if (head.compareAndSet(oldHead, oldHead.next)) {
                return oldHead.value;
            }
        }
    }

    @Override
    public T peek() {
        Node<T> currentHead = head.get();
        if (currentHead == null) {
            return null;
        }

        return currentHead.value;
    }
}

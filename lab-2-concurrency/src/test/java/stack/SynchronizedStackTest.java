package stack;

class SynchronizedStackTest extends StackTest {
    SynchronizedStackTest() {
        super(new SynchronizedStack<>());
    }
}

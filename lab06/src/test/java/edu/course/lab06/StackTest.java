package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void peekKeepsTopElement() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");
        stack.push("dog");

        assertFalse(stack.isEmpty());
        assertEquals("dog", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("dog", stack.pop());
        assertEquals("cat", stack.peek());
    }

    @Test
    void popsIntegersInReverseOrder() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(30, stack.pop());
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void rejectsNullWithoutChangingStack() {
        Stack<String> stack = new Stack<>();
        stack.push("cat");

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("cat", stack.peek());
    }

    @Test
    void emptyStackRejectsPeekAndPop() {
        Stack<Integer> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
        assertTrue(stack.isEmpty());
    }
}

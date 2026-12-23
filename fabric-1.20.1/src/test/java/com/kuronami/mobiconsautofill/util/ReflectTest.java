package com.kuronami.mobiconsautofill.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ReflectTest {
    static final class Leaf {
    }

    static final class Wrapper {
        @SuppressWarnings("unused")
        private final Object inner;

        Wrapper(Object inner) {
            this.inner = inner;
        }
    }

    static final class Holder {
        @SuppressWarnings("unused")
        private final Leaf leaf = new Leaf();
    }

    static final class Shard {
        @SuppressWarnings("unused")
        private final java.util.Optional<String> texture = java.util.Optional.of("fake:texture");
    }

    static final class State {
        @SuppressWarnings("unused")
        private final Shard textureState = new Shard();
    }

    @Test
    void unwrapsNestedWrappersByValue() {
        Leaf leaf = new Leaf();
        Object found = Reflect.unwrapFirst(new Wrapper(new Wrapper(leaf)), Leaf.class, 3);
        assertSame(leaf, found);
    }

    @Test
    void findsFieldByDeclaredType() {
        Object found = Reflect.findDeclaredField(new State(), Shard.class, 2);
        assertInstanceOf(Shard.class, found);
        Object texture = Reflect.findDeclaredField(found, java.util.Optional.class, 1);
        assertInstanceOf(java.util.Optional.class, texture);
    }

    @Test
    void respectsDepthLimit() {
        assertNull(Reflect.findDeclaredField(new Wrapper(new Wrapper(new Holder())), Leaf.class, 1));
    }

    @Test
    void returnsNullForUnrelatedGraph() {
        assertNull(Reflect.unwrapFirst(new Holder(), Wrapper.class, 2));
    }
}

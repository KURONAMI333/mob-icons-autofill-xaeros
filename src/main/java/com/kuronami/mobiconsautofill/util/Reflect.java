package com.kuronami.mobiconsautofill.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Small, type-driven object-graph helpers. They never depend on field names,
 * so they keep working when a library renames or wraps its internals.
 */
public final class Reflect {
    private static final int MAX_VISITED = 512;

    private Reflect() {
    }

    /**
     * Walks the object graph below {@code root} and returns the first field value
     * that is an instance of {@code wrappedType}.
     */
    public static Object unwrapFirst(Object root, Class<?> wrappedType, int maxDepth) {
        return search(root, wrappedType, maxDepth, true);
    }

    /**
     * Walks the object graph below {@code root} and returns the first field value
     * whose declared type is assignable to {@code declaredType}.
     */
    public static Object findDeclaredField(Object root, Class<?> declaredType, int maxDepth) {
        return search(root, declaredType, maxDepth, false);
    }

    private static Object search(Object root, Class<?> wanted, int maxDepth, boolean matchByValue) {
        if (root == null) {
            return null;
        }
        if (!matchByValue && wanted.isInstance(root)) {
            return root;
        }
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        ArrayDeque<Node> queue = new ArrayDeque<>();
        queue.add(new Node(root, 0));
        seen.add(root);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < MAX_VISITED) {
            Node node = queue.poll();
            for (Field field : fieldsOf(node.value.getClass())) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(node.value);
                } catch (Throwable ignored) {
                    continue;
                }
                if (value == null || value == root) {
                    continue;
                }
                boolean matches = matchByValue
                        ? wanted.isInstance(value)
                        : wanted.isAssignableFrom(field.getType());
                if (matches) {
                    return value;
                }
                if (node.depth < maxDepth && isTraversable(value) && seen.add(value)) {
                    queue.add(new Node(value, node.depth + 1));
                }
            }
        }
        return null;
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            Collections.addAll(fields, current.getDeclaredFields());
        }
        return fields;
    }

    private static boolean isTraversable(Object value) {
        Class<?> type = value.getClass();
        if (type.isPrimitive() || type.isEnum() || type.isArray()) {
            return false;
        }
        String name = type.getName();
        return !(name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jdk.")
                || name.startsWith("sun.") || name.startsWith("com.mojang.blaze3d.shaders"));
    }

    private static final class Node {
        final Object value;
        final int depth;

        Node(Object value, int depth) {
            this.value = value;
            this.depth = depth;
        }
    }
}

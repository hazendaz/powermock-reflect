/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.FieldNotFoundException;

/**
 * The Class DeclaredFieldTest.
 */
class DeclaredFieldTest {
    /**
     * The Class Parent.
     */
    static class Parent {
        /** The label. */
        private String label;

        /**
         * Instantiates a new parent.
         */
        Parent() {
        }
    }

    /**
     * The Class Child.
     */
    static class Child extends Parent {
        /** The id. */
        private int id;
        /** The label. */
        private String label;

        /**
         * Instantiates a new child.
         */
        Child() {
        }
    }

    /**
     * Instantiates a new declared field test.
     */
    DeclaredFieldTest() {
    }

    /**
     * Targets hidden fields by declaring class.
     */
    @Test
    void targetsHiddenFieldsByDeclaringClass() {
        Child child = new Child();
        Whitebox.setInternalState(child, "label", "parent", Parent.class);
        Whitebox.setInternalState(child, String.class, "child", Child.class);
        assertThat(Whitebox.getInternalState(child, String.class, Parent.class)).isEqualTo("parent");
        assertThat(Whitebox.<String> getInternalState(child, "label", Child.class)).isEqualTo("child");
    }

    /**
     * Restricts lookup to declared fields.
     */
    @Test
    void restrictsLookupToDeclaredFields() {
        Child child = new Child();
        assertThrows(FieldNotFoundException.class, () -> Whitebox.getInternalState(child, int.class, Parent.class));
        assertThrows(FieldNotFoundException.class, () -> Whitebox.getInternalState(child, "id", Parent.class));
        assertThrows(FieldNotFoundException.class, () -> Whitebox.setInternalState(child, "id", 1, Parent.class));
    }

    /**
     * Rejects invalid names for both reads and writes.
     */
    @Test
    void rejectsInvalidNamesForBothReadsAndWrites() {
        Child child = new Child();
        for (String name : new String[] { null, "", " label" }) {
            assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(child, name, Child.class));
            assertThrows(IllegalArgumentException.class,
                    () -> Whitebox.setInternalState(child, name, "x", Child.class));
        }
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(null, "label", Child.class));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.setInternalState(null, "label", "x", Child.class));
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.setInternalState(child, "label", "x", (Class<?>) null));
    }

    /**
     * Requires target field type and declaring class for typed access.
     */
    @Test
    void requiresTargetFieldTypeAndDeclaringClassForTypedAccess() {
        Child child = new Child();
        Class<String> missing = null;
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(null, String.class, Child.class));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(child, missing, Child.class));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(child, String.class, null));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.setInternalState(child, missing, "x", Child.class));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.setInternalState(child, String.class, "x", null));
    }

    /**
     * The Class Primitives.
     */
    static class Primitives {
        /** The number. */
        final int number = 0;
        /** The small. */
        final short small = 0;
        /** The large. */
        final long large = 0;
        /** The octet. */
        final byte octet = 0;
        /** The enabled. */
        final boolean enabled = false;
        /** The fraction. */
        final float fraction = 0;
        /** The decimal. */
        final double decimal = 0;
        /** The letter. */
        final char letter = ' ';

        /**
         * Instantiates a new primitives.
         */
        Primitives() {
        }
    }

    /**
     * Updates final primitive fields with their boxed values.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void updatesFinalPrimitiveFieldsWithTheirBoxedValues() throws Exception {
        Primitives target = new Primitives();
        checkWrite(target, "number", 17);
        checkWrite(target, "small", (short) -42);
        checkWrite(target, "large", Long.MAX_VALUE);
        checkWrite(target, "octet", (byte) 12);
        checkWrite(target, "enabled", true);
        checkWrite(target, "fraction", 1.5f);
        checkWrite(target, "decimal", -2.75d);
        checkWrite(target, "letter", 'Z');
    }

    /**
     * Check write.
     *
     * @param target
     *            the target
     * @param name
     *            the name
     * @param value
     *            the value
     *
     * @throws Exception
     *             the exception
     */
    private static void checkWrite(Primitives target, String name, Object value) throws Exception {
        Whitebox.setInternalState(target, name, value);
        assertThat(Primitives.class.getDeclaredField(name).get(target)).as(name).isEqualTo(value);
    }
}

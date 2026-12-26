/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package org.powermock.reflect;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.internal.WhiteboxImpl;

/**
 * A test case to demonstrate an issue {@link org.powermock.reflect.internal.WhiteboxImpl#getField(Class, String)}. As
 * the class hierarchy for the given Class is ascended, if the field is not found in the parent class, the interfaces
 * are checked before the grandparent class. The problem is that the getSuperclass() method will always return null for
 * the Class representing the interface. The current implementation of WhiteboxImpl blindly adds this null to the
 * {@code examine} LinkedList.
 *
 * @author Ben Chatelain
 */
class WhiteBoxGetFieldTest {

    /**
     * The Interface SomeInterface.
     */
    interface SomeInterface {
    }

    /**
     * The Class GrandParentClass.
     */
    static class GrandParentClass {
        /** The field a. */
        @SuppressWarnings("unused")
        private String fieldA;

        /**
         * Instantiates a new grand parent class.
         */
        GrandParentClass() {
        }
    }

    /**
     * The Class ParentClass.
     */
    static class ParentClass extends GrandParentClass {

        /**
         * Instantiates a new parent class.
         */
        ParentClass() {
        }
    }

    /**
     * The Class ClassUnderTest.
     */
    static class ClassUnderTest extends ParentClass implements SomeInterface {
        /** The field b. */
        @SuppressWarnings("unused")
        private String fieldB;

        /**
         * Instantiates a new class under test.
         */
        ClassUnderTest() {
        }
    }

    /**
     * Instantiates a new white box get field test.
     */
    WhiteBoxGetFieldTest() {
    }

    /**
     * Verifies that <a href="http://code.google.com/p/powermock/issues/detail?id=149">issue 149</a> has been resolved.
     */
    @Test
    void testGetField() {
        Field fieldA = WhiteboxImpl.getField(ClassUnderTest.class, "fieldA");
        assertThat(fieldA).isNotNull();
    }
}

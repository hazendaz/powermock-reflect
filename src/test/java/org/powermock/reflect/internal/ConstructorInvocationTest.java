/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.ConstructorNotFoundException;
import org.powermock.reflect.exceptions.TooManyConstructorsFoundException;

/**
 * The Class ConstructorInvocationTest.
 */
class ConstructorInvocationTest {
    /**
     * Instantiates a new constructor invocation test.
     */
    ConstructorInvocationTest() {
    }

    /**
     * Reports unknown argument type when no constructor can be selected.
     */
    @Test
    void reportsUnknownArgumentTypeWhenNoConstructorCanBeSelected() {
        assertThat(assertThrows(ConstructorNotFoundException.class,
                () -> Whitebox.invokeConstructor(Numeric.class, (Object) null))).hasMessageContaining("null");
    }

    /**
     * The Class Numeric.
     */
    static class Numeric {
        /** The selected. */
        final String selected;

        /**
         * Instantiates a new numeric.
         *
         * @param value
         *            the value
         */
        Numeric(int value) {
            selected = "primitive";
        }

        /**
         * Instantiates a new numeric.
         *
         * @param value
         *            the value
         */
        Numeric(Integer value) {
            selected = "boxed";
        }
    }

    /**
     * The Class Text.
     */
    static class Text {
        /** The selected. */
        final String selected;

        /**
         * Instantiates a new text.
         *
         * @param value
         *            the value
         */
        Text(Object value) {
            selected = "general";
        }

        /**
         * Instantiates a new text.
         *
         * @param value
         *            the value
         */
        Text(String value) {
            selected = "specific";
        }
    }

    /**
     * The Class Failure.
     */
    static class Failure {
        /**
         * Instantiates a new failure.
         *
         * @param cause
         *            the cause
         *
         * @throws Throwable
         *             the throwable
         */
        private Failure(Throwable cause) throws Throwable {
            throw cause;
        }
    }

    /**
     * Requires explicit signature for competing primitive and wrapper constructors.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void requiresExplicitSignatureForCompetingPrimitiveAndWrapperConstructors() throws Exception {
        assertThrows(TooManyConstructorsFoundException.class, () -> Whitebox.invokeConstructor(Numeric.class, 7));
        assertThat(Whitebox.invokeConstructor(Numeric.class, new Class<?>[] { int.class }, new Object[] { 7 }).selected)
                .isEqualTo("primitive");
        assertThat(Whitebox.invokeConstructor(Numeric.class, new Class<?>[] { Integer.class },
                new Object[] { 7 }).selected).isEqualTo("boxed");
    }

    /**
     * Prefers more specific reference constructor.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void prefersMoreSpecificReferenceConstructor() throws Exception {
        assertThat(Whitebox.invokeConstructor(Text.class, "text").selected).isEqualTo("specific");
        assertThat(Whitebox.invokeConstructor(Text.class, new Object()).selected).isEqualTo("general");
    }

    /**
     * Handles null argument arrays for default constructor.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void handlesNullArgumentArraysForDefaultConstructor() throws Exception {
        assertThat(Whitebox.invokeConstructor(Object.class, (Object[]) null)).isNotNull();
        assertThat(Whitebox.invokeConstructor(Object.class, null, (Object[]) null)).isNotNull();
        assertThat(Whitebox.invokeConstructor(Object.class, new Class<?>[0], (Object[]) null)).isNotNull();
    }

    /**
     * Rejects missing and incompatible varargs constructors.
     */
    @Test
    void rejectsMissingAndIncompatibleVarargsConstructors() {
        assertThrows(ConstructorNotFoundException.class, () -> Whitebox.invokeConstructor(Numeric.class, "invalid"));
        assertThrows(ConstructorNotFoundException.class, () -> Whitebox.invokeConstructor(Words.class, 1, 2));
    }

    /**
     * The Record Words.
     *
     * @param values
     *            the values
     */
    record Words(String... values) {
    }

    /**
     * Unwraps exceptions and errors but wraps other throwables.
     */
    @Test
    void unwrapsExceptionsAndErrorsButWrapsOtherThrowables() {
        Exception checked = new Exception("checked");
        AssertionError error = new AssertionError("error");
        Throwable other = new Throwable("other");
        assertThat(assertThrows(Exception.class, () -> Whitebox.invokeConstructor(Failure.class, checked)))
                .isSameAs(checked);
        assertThat(assertThrows(AssertionError.class, () -> Whitebox.invokeConstructor(Failure.class, error)))
                .isSameAs(error);
        assertThat(assertThrows(Exception.class, () -> Whitebox.invokeConstructor(Failure.class, other)))
                .hasCause(other);
    }

    /**
     * Allocates concrete class without running constructor.
     */
    @Test
    void allocatesConcreteClassWithoutRunningConstructor() {
        assertThat(Whitebox.newInstance(Text.class).selected).isNull();
    }
}

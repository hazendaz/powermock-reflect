/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.ConstructorNotFoundException;
import org.powermock.reflect.exceptions.MethodNotFoundException;
import org.powermock.reflect.exceptions.TooManyMethodsFoundException;

/**
 * The Class MemberLookupTest.
 */
class MemberLookupTest {
    /**
     * Instantiates a new member lookup test.
     */
    MemberLookupTest() {
    }

    /**
     * Requires at least two methods to report ambiguity.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void requiresAtLeastTwoMethodsToReportAmbiguity() throws Exception {
        Method[] single = { Reader.class.getDeclaredMethod("read") };
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.throwExceptionWhenMultipleMethodMatchesFound("name", null));
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.throwExceptionWhenMultipleMethodMatchesFound("name", single));
    }

    /**
     * The Interface Reader.
     */
    interface Reader {
        /**
         * Read.
         *
         * @return the string
         */
        String read();
    }

    /**
     * The Interface Channel.
     */
    interface Channel extends Reader {
        /**
         * Write.
         *
         * @param text
         *            the text
         */
        void write(String text);
    }

    /**
     * The Class Buffer.
     */
    static class Buffer {
        /**
         * Instantiates a new buffer.
         */
        private Buffer() {
        }

        /**
         * Instantiates a new buffer.
         *
         * @param size
         *            the size
         */
        private Buffer(int size) {
        }

        /**
         * Write.
         *
         * @param number
         *            the number
         */
        private void write(int number) {
        }

        /**
         * Write.
         *
         * @param text
         *            the text
         */
        private void write(String text) {
        }

        /**
         * Write.
         */
        private void write() {
        }

        /**
         * Send.
         *
         * @param number
         *            the number
         */
        private void send(int number) {
        }

        /**
         * Send.
         *
         * @param text
         *            the text
         */
        private void send(String text) {
        }

        /**
         * Reset.
         */
        private static void reset() {
        }
    }

    /**
     * Includes inherited interface methods.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void includesInheritedInterfaceMethods() throws Exception {
        assertThat(Whitebox.getMethods(Channel.class, "read", "write")).containsExactlyInAnyOrder(
                Reader.class.getMethod("read"), Channel.class.getMethod("write", String.class));
    }

    /**
     * Distinguishes missing names from unknown methods.
     */
    @Test
    void distinguishesMissingNamesFromUnknownMethods() {
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getMethods(Buffer.class));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getMethods(Buffer.class, (String[]) null));
        assertThrows(MethodNotFoundException.class, () -> Whitebox.getMethods(Buffer.class, "open", "close"));
    }

    /**
     * Matches boxed arguments only when exact matching is disabled.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void matchesBoxedArgumentsOnlyWhenExactMatchingIsDisabled() throws Exception {
        Class<?>[] boxed = { Integer.class };
        Method write = Buffer.class.getDeclaredMethod("write", int.class);
        assertThat(WhiteboxImpl.getMethods(Buffer.class, "write", new Class<?>[] { int.class }, true))
                .containsExactly(write);
        assertThat(WhiteboxImpl.getMethods(Buffer.class, "write", boxed, false)).containsExactly(write);
        assertThrows(MethodNotFoundException.class, () -> WhiteboxImpl.getMethods(Buffer.class, "write", boxed, true));
    }

    /**
     * Excludes only requested overload.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void excludesOnlyRequestedOverload() throws Exception {
        Method text = Buffer.class.getDeclaredMethod("write", String.class);
        Method number = Buffer.class.getDeclaredMethod("write", int.class);
        Method empty = Buffer.class.getDeclaredMethod("write");
        assertThat(WhiteboxImpl.getAllMethodsExcept(Buffer.class, "write", new Class<?>[] { String.class }))
                .contains(number, empty).doesNotContain(text);
        assertThat(WhiteboxImpl.getAllMethodsExcept(Buffer.class, "write", null))
                .contains(Buffer.class.getDeclaredMethod("reset")).doesNotContain(text, number, empty);
        assertThat(WhiteboxImpl.getAllMethodExcept(Buffer.class, "write", "reset")).extracting(Method::getName)
                .contains("toString").doesNotContain("write", "reset");
    }

    /**
     * Detects mixed static and instance methods.
     */
    @Test
    void detectsMixedStaticAndInstanceMethods() {
        assertThat(WhiteboxImpl.areAllMethodsStatic(Whitebox.getMethods(Buffer.class, "reset"))).isTrue();
        assertThat(WhiteboxImpl.areAllMethodsStatic(Whitebox.getMethods(Buffer.class, "reset", "write"))).isFalse();
    }

    /**
     * Resolves overloads by signature or defaults to no arguments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesOverloadsBySignatureOrDefaultsToNoArguments() throws Exception {
        assertThat(WhiteboxImpl.findMethod(Buffer.class, "write")).isEqualTo(Buffer.class.getDeclaredMethod("write"));
        assertThat(WhiteboxImpl.findMethod(Buffer.class, "write", String.class))
                .isEqualTo(Buffer.class.getDeclaredMethod("write", String.class));
        assertThat(WhiteboxImpl.findMethod(Buffer.class, "missing")).isNull();
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.findMethod(Buffer.class, null, (Class<?>[]) null));
        assertThrows(TooManyMethodsFoundException.class, () -> WhiteboxImpl.findMethod(Buffer.class, "send"));
    }

    /**
     * Distinguishes declared constructors from parent constructor.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void distinguishesDeclaredConstructorsFromParentConstructor() throws Exception {
        assertThat(WhiteboxImpl.getAllConstructors(Buffer.class)).containsExactlyInAnyOrder(
                Buffer.class.getDeclaredConstructor(), Buffer.class.getDeclaredConstructor(int.class));
        assertThat(Whitebox.getFirstParentConstructor(Buffer.class)).isEqualTo(Object.class.getDeclaredConstructor());
        assertThrows(ConstructorNotFoundException.class, () -> Whitebox.getFirstParentConstructor(Object.class));
    }
}

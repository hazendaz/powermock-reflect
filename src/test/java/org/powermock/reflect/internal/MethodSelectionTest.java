/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.Serializable;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.MethodNotFoundException;
import org.powermock.reflect.exceptions.TooManyMethodsFoundException;

/**
 * The Class MethodSelectionTest.
 */
class MethodSelectionTest {
    /**
     * The Class VariableArity.
     */
    static class VariableArity {
        /**
         * Instantiates a new variable arity.
         */
        VariableArity() {
        }

        /**
         * Join.
         *
         * @param parts
         *            the parts
         *
         * @return the string
         */
        private String join(String... parts) {
            return String.join("", parts);
        }
    }

    /**
     * The Class FixedArity.
     */
    static class FixedArity extends VariableArity {
        /**
         * Instantiates a new fixed arity.
         */
        FixedArity() {
        }

        /**
         * Join.
         *
         * @param first
         *            the first
         * @param second
         *            the second
         *
         * @return the string
         */
        private String join(String first, String second) {
            return first + second;
        }
    }

    /**
     * Instantiates a new method selection test.
     */
    MethodSelectionTest() {
    }

    /**
     * Explicit signature resolves competing fixed and variable arity methods.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void explicitSignatureResolvesCompetingFixedAndVariableArityMethods() throws Exception {
        FixedArity target = new FixedArity();
        assertThrows(TooManyMethodsFoundException.class, () -> Whitebox.invokeMethod(target, "join", "a", "b"));
        assertThat(
                Whitebox.<String> invokeMethod(target, "join", new Class<?>[] { String.class, String.class }, "a", "b"))
                        .isEqualTo("ab");
    }

    /**
     * The Interface Mixed.
     */
    interface Mixed {
        /**
         * Save.
         *
         * @param key
         *            the key
         * @param value
         *            the value
         */
        void save(String key, Number value);

        /**
         * Save.
         *
         * @param key
         *            the key
         * @param value
         *            the value
         */
        void save(CharSequence key, Object value);
    }

    /**
     * Resolves overloads with heterogeneous arguments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesOverloadsWithHeterogeneousArguments() throws Exception {
        assertThat(WhiteboxImpl.findMethodOrThrowException(Mixed.class, Mixed.class, "save", new Object[] { "key", 1 }))
                .isEqualTo(Mixed.class.getMethod("save", String.class, Number.class));
    }

    /**
     * The Class CallbackLookalike.
     */
    static class CallbackLookalike {
        /**
         * Instantiates a new callback lookalike.
         */
        CallbackLookalike() {
        }

        /**
         * Cglib set thread callbacks.
         */
        public static void CGLIB$SET_THREAD_CALLBACKS() {
        }
    }

    /**
     * Callback name alone does not identify a proxy.
     */
    @Test
    void callbackNameAloneDoesNotIdentifyAProxy() {
        assertThat(Whitebox.getUnproxyType(CallbackLookalike.class)).isEqualTo(CallbackLookalike.class);
    }

    /**
     * The Interface Operations.
     */
    interface Operations {
        /**
         * Size.
         *
         * @return the int
         */
        int size();

        /**
         * Active.
         *
         * @return true, if successful
         */
        boolean active();

        /**
         * Lookup.
         *
         * @param key
         *            the key
         *
         * @return the string
         */
        String lookup(String key);

        /**
         * Lookup.
         *
         * @return the string
         */
        String lookup();

        /**
         * Accept.
         *
         * @param value
         *            the value
         */
        void accept(int value);
    }

    /**
     * Generated interface returns default values.
     */
    @Test
    void generatedInterfaceReturnsDefaultValues() {
        Operations operations = Whitebox.newInstance(Operations.class);
        assertThat(operations.size()).isZero();
        assertThat(operations.active()).isFalse();
        assertThat(operations.lookup("key")).isNull();
    }

    /**
     * Resolves by parameter type or name alone.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesByParameterTypeOrNameAlone() throws Exception {
        assertThat(WhiteboxImpl.findMethod(Operations.class, null, int.class))
                .isEqualTo(Operations.class.getDeclaredMethod("accept", int.class));
        assertThat(WhiteboxImpl.findMethod(Operations.class, "lookup", (Class<?>[]) null))
                .isEqualTo(Operations.class.getDeclaredMethod("lookup"));
        assertThat(WhiteboxImpl.getAllMethodsExcept(Operations.class, "lookup", new Class<?>[0]))
                .extracting(java.lang.reflect.Method::getName).contains("size").doesNotContain("lookup");
    }

    /**
     * Distinguishes null argument from empty argument list.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void distinguishesNullArgumentFromEmptyArgumentList() throws Exception {
        Operations operations = Whitebox.newInstance(Operations.class);
        assertThat(WhiteboxImpl.findMethodOrThrowException(operations, Operations.class, "lookup", null))
                .isEqualTo(Operations.class.getDeclaredMethod("lookup", String.class));
        assertThat(WhiteboxImpl.findMethodOrThrowException(operations, Operations.class, "lookup", new Object[0]))
                .isEqualTo(Operations.class.getDeclaredMethod("lookup"));
        assertThrows(MethodNotFoundException.class,
                () -> WhiteboxImpl.findMethodOrThrowException(operations, Operations.class, "accept", null));
    }

    /**
     * The Interface Specific.
     */
    interface Specific {
        /**
         * General.
         *
         * @param left
         *            the left
         * @param right
         *            the right
         */
        void general(Object left, Object right);

        /**
         * Narrow.
         *
         * @param left
         *            the left
         * @param right
         *            the right
         */
        void narrow(String left, String right);
    }

    /**
     * The Interface Crossed.
     */
    interface Crossed {
        /**
         * Left.
         *
         * @param left
         *            the left
         * @param right
         *            the right
         */
        void left(String left, Object right);

        /**
         * Right.
         *
         * @param left
         *            the left
         * @param right
         *            the right
         */
        void right(Object left, String right);
    }

    /**
     * The Interface Unrelated.
     */
    interface Unrelated {
        /**
         * Serial.
         *
         * @param value
         *            the value
         */
        void serial(Serializable value);

        /**
         * Text.
         *
         * @param value
         *            the value
         */
        void text(CharSequence value);
    }

    /**
     * Selects method that is more specific for both arguments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void selectsMethodThatIsMoreSpecificForBothArguments() throws Exception {
        assertThat(WhiteboxImpl.findMethodOrThrowException(Specific.class, Specific.class, null,
                new Object[] { "a", "b" })).isEqualTo(Specific.class.getMethod("narrow", String.class, String.class));
        assertThrows(TooManyMethodsFoundException.class,
                () -> WhiteboxImpl.findMethod(Specific.class, null, String.class, String.class));
    }

    /**
     * Rejects competing or unrelated parameter types.
     */
    @Test
    void rejectsCompetingOrUnrelatedParameterTypes() {
        assertThrows(TooManyMethodsFoundException.class, () -> WhiteboxImpl.findMethodOrThrowException(Crossed.class,
                Crossed.class, null, new Object[] { "a", "b" }));
        assertThrows(TooManyMethodsFoundException.class, () -> WhiteboxImpl.findMethodOrThrowException(Unrelated.class,
                Unrelated.class, null, new Object[] { "a" }));
    }

    /**
     * Reports missing name and signature.
     */
    @Test
    void reportsMissingNameAndSignature() {
        assertThat(assertThrows(MethodNotFoundException.class, () -> Whitebox.getMethod(Operations.class, "missing")))
                .hasMessageContaining("missing").hasMessageContaining("<none>");
        assertThat(assertThrows(MethodNotFoundException.class, () -> WhiteboxImpl
                .findMethodOrThrowException(Operations.class, Operations.class, null, new Object[] { true })))
                        .hasMessageContaining("java.lang.Boolean");
    }
}

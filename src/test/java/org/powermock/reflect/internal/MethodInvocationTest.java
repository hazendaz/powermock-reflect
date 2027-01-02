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
import org.powermock.reflect.exceptions.MethodInvocationException;
import org.powermock.reflect.exceptions.MethodNotFoundException;
import org.powermock.reflect.exceptions.TooManyMethodsFoundException;

/**
 * The Class MethodInvocationTest.
 */
class MethodInvocationTest {
    /**
     * Instantiates a new method invocation test.
     */
    MethodInvocationTest() {
    }

    /**
     * Preserves invocation error details.
     */
    @Test
    void preservesInvocationErrorDetails() {
        var cause = new IllegalArgumentException("argument");
        assertThat(new MethodInvocationException("failure")).hasMessage("failure").hasNoCause();
        assertThat(new MethodInvocationException("failure", cause)).hasMessage("failure").hasCause(cause);
    }

    /**
     * Invokes private conversion with two array arguments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void invokesPrivateConversionWithTwoArrayArguments() throws Exception {
        Class<?>[] declared = { Integer.class, CharSequence.class, Number.class };
        Object[] values = { null, "text", 42L };
        Class<?>[] result = Whitebox.invokeMethod((Object) WhiteboxImpl.class, "convertArgumentTypesToPrimitive",
                new Class<?>[] { Class[].class, Object[].class }, declared, values);
        assertThat(result).containsExactly(int.class, String.class, long.class);
        assertThat(declared).containsExactly(Integer.class, CharSequence.class, Number.class);
    }

    /**
     * The Interface Source.
     */
    interface Source {
        /**
         * Read.
         *
         * @return the string
         */
        String read();
    }

    /**
     * The Interface Store.
     */
    interface Store extends Source {
        /**
         * Write.
         *
         * @param value
         *            the value
         */
        void write(String value);

        /**
         * Remove.
         *
         * @param value
         *            the value
         */
        void remove(String value);
    }

    /**
     * The Class Base.
     */
    static class Base {
        /**
         * Instantiates a new base.
         */
        Base() {
        }

        /**
         * Label.
         *
         * @param value
         *            the value
         *
         * @return the string
         */
        private String label(String value) {
            return "base-" + value;
        }

        /**
         * Fail.
         *
         * @param problem
         *            the problem
         *
         * @throws Throwable
         *             the throwable
         */
        private void fail(Throwable problem) throws Throwable {
            throw problem;
        }
    }

    /**
     * The Class Child.
     */
    static class Child extends Base {
        /**
         * Instantiates a new child.
         */
        Child() {
        }

        /**
         * Label.
         *
         * @param value
         *            the value
         *
         * @return the string
         */
        private String label(String value) {
            return "child-" + value;
        }
    }

    /**
     * The Class Calculator.
     */
    static class Calculator {
        /**
         * Instantiates a new calculator.
         */
        Calculator() {
        }

        /**
         * Add.
         *
         * @param x
         *            the x
         * @param y
         *            the y
         *
         * @return the int
         */
        private static int add(int x, int y) {
            return x + y;
        }
    }

    /**
     * Finds inherited interface method with no parameters.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void findsInheritedInterfaceMethodWithNoParameters() throws Exception {
        Method read = Source.class.getDeclaredMethod("read");
        assertThat(Whitebox.getMethod(Store.class, (Class<?>[]) null)).isEqualTo(read);
        assertThat(Whitebox.getMethod(Store.class, "read", (Class<?>[]) null)).isEqualTo(read);
        assertThat(Whitebox.getMethod(Store.class, "write", String.class))
                .isEqualTo(Store.class.getMethod("write", String.class));
    }

    /**
     * Distinguishes ambiguous and missing signatures.
     */
    @Test
    void distinguishesAmbiguousAndMissingSignatures() {
        assertThrows(TooManyMethodsFoundException.class, () -> Whitebox.getMethod(Store.class, String.class));
        assertThrows(MethodNotFoundException.class, () -> Whitebox.getMethod(Store.class, int.class));
        assertThrows(MethodNotFoundException.class, () -> Whitebox.getMethod(Store.class, "read", int.class));
    }

    /**
     * Invokes private method on specified parent.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void invokesPrivateMethodOnSpecifiedParent() throws Exception {
        Child child = new Child();
        Class<?>[] types = { String.class };
        assertThat(Whitebox.<String> invokeMethod(child, Base.class, "label", "a")).isEqualTo("base-a");
        assertThat(Whitebox.<String> invokeMethod(child, Base.class, "label", types, "b")).isEqualTo("base-b");
        assertThat(Whitebox.<String> invokeMethod(child, "label", Child.class, types, "c")).isEqualTo("child-c");
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.invokeMethod((Object) null, Base.class, "label", types, "d"));
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.invokeMethod((Object) null, Base.class, "label", "d"));
    }

    /**
     * Selects static method by arguments.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void selectsStaticMethodByArguments() throws Exception {
        assertThat(Whitebox.<Integer> invokeMethod(Calculator.class, 2, 3)).isEqualTo(5);
    }

    /**
     * Restores access and propagates original failure.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void restoresAccessAndPropagatesOriginalFailure() throws Exception {
        Base target = new Base();
        Method method = Base.class.getDeclaredMethod("fail", Throwable.class);
        Exception problem = new Exception("checked");
        AssertionError error = new AssertionError("error");
        Throwable other = new Throwable("other");
        assertThat(assertThrows(Exception.class, () -> WhiteboxImpl.performMethodInvocation(target, method, problem)))
                .isSameAs(problem);
        assertThat(AccessProbe.canAccess(method, target)).isFalse();
        assertThat(
                assertThrows(AssertionError.class, () -> WhiteboxImpl.performMethodInvocation(target, method, error)))
                        .isSameAs(error);
        assertThat(assertThrows(MethodInvocationException.class,
                () -> WhiteboxImpl.performMethodInvocation(target, method, other))).hasCause(other);
    }

    /**
     * Resolves types for instances class tokens and null.
     */
    @Test
    void resolvesTypesForInstancesClassTokensAndNull() {
        assertThat(Whitebox.getType(new Child())).isEqualTo(Child.class);
        assertThat(Whitebox.getType(Child.class)).isEqualTo(Child.class);
        assertThat(Whitebox.getType(null)).isNull();
        assertThat(Whitebox.getUnproxyType(Child.class)).isEqualTo(Child.class);
        assertThat(Whitebox.getUnproxyType(null)).isNull();
    }
}

/**
 * The Class AccessProbe.
 */
class AccessProbe {
    /**
     * Instantiates a new access probe.
     */
    AccessProbe() {
    }

    /**
     * Can access.
     *
     * @param method
     *            the method
     * @param target
     *            the target
     *
     * @return true, if successful
     */
    static boolean canAccess(Method method, Object target) {
        return method.canAccess(target);
    }
}

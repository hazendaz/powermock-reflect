/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.powermock.core.IndicateReloadClass;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.ConstructorNotFoundException;
import org.powermock.reflect.exceptions.TooManyConstructorsFoundException;
import org.powermock.reflect.internal.comparator.ComparatorFactory;

/**
 * The Class ConstructorFinderTest.
 */
class ConstructorFinderTest {
    /**
     * Instantiates a new constructor finder test.
     */
    ConstructorFinderTest() {
    }

    /**
     * Distinguishes primitive from reference when argument is null.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void distinguishesPrimitiveFromReferenceWhenArgumentIsNull() throws Exception {
        assertThat(new ConstructorFinder(Integer.class, (Object) null).findConstructor())
                .isEqualTo(Integer.class.getConstructor(String.class));
        assertThrows(ConstructorNotFoundException.class,
                () -> new ConstructorFinder(Inner.class, (Object[]) null).findConstructor());
    }

    /**
     * The Class Transformed.
     */
    static class Transformed {
        /**
         * Instantiates a new transformed.
         *
         * @param name
         *            the name
         */
        Transformed(String name) {
        }

        /**
         * Instantiates a new transformed.
         *
         * @param name
         *            the name
         * @param marker
         *            the marker
         */
        Transformed(String name, IndicateReloadClass marker) {
        }
    }

    /**
     * Ignores power mock reload constructor even when arguments match.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void ignoresPowerMockReloadConstructorEvenWhenArgumentsMatch() throws Exception {
        assertThat(WhiteboxImpl.findConstructorOrThrowException(Transformed.class))
                .isEqualTo(Transformed.class.getDeclaredConstructor(String.class));
        assertThrows(ConstructorNotFoundException.class,
                () -> WhiteboxImpl.findUniqueConstructorOrThrowException(Transformed.class, "value", null));
    }

    /**
     * Rejects missing and singleton ambiguity reports.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void rejectsMissingAndSingletonAmbiguityReports() throws Exception {
        var single = new java.lang.reflect.Constructor<?>[] { Choice.class.getDeclaredConstructor() };
        var finder = new ConstructorFinder(Choice.class);
        assertThrows(IllegalArgumentException.class,
                () -> finder.throwExceptionWhenMultipleConstructorMatchesFound(null));
        assertThrows(IllegalArgumentException.class,
                () -> finder.throwExceptionWhenMultipleConstructorMatchesFound(single));
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.throwExceptionWhenMultipleConstructorMatchesFound(null));
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.throwExceptionWhenMultipleConstructorMatchesFound(single));
    }

    /**
     * Includes enclosing instance for local and anonymous classes.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void includesEnclosingInstanceForLocalAndAnonymousClasses() throws Exception {
        /**
         * The Class Local.
         */
        class Local {

            /**
             * Instantiates a new local.
             */
            Local() {
            }
        }
        Class<?> anonymous = new Object() {
        }.getClass();
        assertThat(new ConstructorFinder(Local.class).findConstructor())
                .isEqualTo(Local.class.getDeclaredConstructor(ConstructorFinderTest.class));
        assertThat(new ConstructorFinder(anonymous).findConstructor())
                .isEqualTo(anonymous.getDeclaredConstructor(ConstructorFinderTest.class));
    }

    /**
     * Reports absent constructor with argument types.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void reportsAbsentConstructorWithArgumentTypes() throws Exception {
        WhiteboxImpl.throwExceptionIfConstructorWasNotFound(Choice.class, Choice.class.getDeclaredConstructor());
        assertThat(assertThrows(ConstructorNotFoundException.class,
                () -> WhiteboxImpl.throwExceptionIfConstructorWasNotFound(Choice.class, null, "text", 1)))
                        .hasMessageContaining(Choice.class.getName())
                        .hasMessageContaining("java.lang.String, java.lang.Integer");
    }

    /**
     * The Class Overloads.
     */
    static class Overloads {
        /**
         * Instantiates a new overloads.
         *
         * @param value
         *            the value
         */
        Overloads(Object value) {
        }

        /**
         * Instantiates a new overloads.
         *
         * @param value
         *            the value
         */
        Overloads(String value) {
        }

        /**
         * Instantiates a new overloads.
         *
         * @param values
         *            the values
         */
        Overloads(Object... values) {
        }

        /**
         * Instantiates a new overloads.
         *
         * @param values
         *            the values
         */
        Overloads(String[] values) {
        }
    }

    /**
     * Orders specific constructors before general and varargs overloads.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void ordersSpecificConstructorsBeforeGeneralAndVarargsOverloads() throws Exception {
        var comparator = ComparatorFactory.createConstructorComparator();
        var specific = Overloads.class.getDeclaredConstructor(String.class);
        var general = Overloads.class.getDeclaredConstructor(Object.class);
        var varargs = Overloads.class.getDeclaredConstructor(Object[].class);
        var strings = Overloads.class.getDeclaredConstructor(String[].class);
        assertThat(comparator.compare(strings, varargs)).isNegative();
        assertThat(comparator.compare(varargs, strings)).isPositive();
        assertThat(comparator.compare(general, strings)).isNegative();
        assertThat(comparator.compare(specific, general)).isNegative();
        assertThat(comparator.compare(general, specific)).isPositive();
        assertThat(comparator.compare(general, varargs)).isNegative();
        assertThat(comparator.compare(varargs, general)).isPositive();
        assertThat(comparator.compare(specific, specific)).isZero();
    }

    /**
     * The Record Item.
     *
     * @param id
     *            the id
     * @param name
     *            the name
     */
    private record Item(int id, String name) {
    }

    /**
     * Invokes private constructor with explicit signature.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void invokesPrivateConstructorWithExplicitSignature() throws Exception {
        Class<?>[] signature = { int.class, String.class };
        Item item = Whitebox.invokeConstructor(Item.class, signature, new Object[] { 17, "sample" });
        assertThat(item).isEqualTo(new Item(17, "sample"));
        assertThat(Whitebox.getConstructor(Item.class, signature))
                .isEqualTo(Item.class.getDeclaredConstructor(signature));
        assertThat(WhiteboxImpl.findUniqueConstructorOrThrowException(Item.class, 17, "sample"))
                .isEqualTo(Item.class.getDeclaredConstructor(signature));
    }

    /**
     * Distinguishes wrong argument count from missing signature.
     */
    @Test
    void distinguishesWrongArgumentCountFromMissingSignature() {
        Class<?>[] signature = { String.class };
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.invokeConstructor(Item.class, signature, new Object[0]));
        assertThrows(ConstructorNotFoundException.class,
                () -> Whitebox.invokeConstructor(Item.class, signature, new Object[] { "sample" }));
        assertThrows(ConstructorNotFoundException.class, () -> Whitebox.getConstructor(Item.class, signature));
    }

    /**
     * Default lookup requires no argument constructor.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void defaultLookupRequiresNoArgumentConstructor() throws Exception {
        assertThat(WhiteboxImpl.findDefaultConstructorOrThrowException(Choice.class))
                .isEqualTo(Choice.class.getDeclaredConstructor());
        assertThrows(ConstructorNotFoundException.class,
                () -> WhiteboxImpl.findDefaultConstructorOrThrowException(Item.class));
        assertThrows(IllegalArgumentException.class, () -> WhiteboxImpl.findDefaultConstructorOrThrowException(null));
    }

    /**
     * Lookup without signature requires single constructor.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void lookupWithoutSignatureRequiresSingleConstructor() throws Exception {
        assertThat(WhiteboxImpl.findConstructorOrThrowException(Item.class))
                .isEqualTo(Item.class.getDeclaredConstructor(int.class, String.class));
        assertThrows(TooManyConstructorsFoundException.class,
                () -> WhiteboxImpl.findConstructorOrThrowException(Choice.class));
    }

    /**
     * The Class Choice.
     */
    static class Choice {
        /**
         * Instantiates a new choice.
         */
        Choice() {
        }

        /**
         * Instantiates a new choice.
         *
         * @param value
         *            the value
         */
        Choice(int value) {
        }

        /**
         * Instantiates a new choice.
         *
         * @param value
         *            the value
         */
        Choice(String value) {
        }

        /**
         * Instantiates a new choice.
         *
         * @param type
         *            the type
         */
        Choice(Class<?> type) {
        }
    }

    /**
     * The Class Words.
     */
    static class Words {
        /**
         * Instantiates a new words.
         *
         * @param words
         *            the words
         */
        Words(String... words) {
        }
    }

    /**
     * The Class Inner.
     */
    class Inner {

        /**
         * Instantiates a new inner.
         */
        Inner() {
        }
    }

    /**
     * Selects by arity and argument type.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void selectsByArityAndArgumentType() throws Exception {
        assertThat(new ConstructorFinder(Choice.class).findConstructor())
                .isEqualTo(Choice.class.getDeclaredConstructor());
        assertThat(new ConstructorFinder(Choice.class, 42).findConstructor())
                .isEqualTo(Choice.class.getDeclaredConstructor(int.class));
        assertThat(new ConstructorFinder(Choice.class, "text").findConstructor())
                .isEqualTo(Choice.class.getDeclaredConstructor(String.class));
        assertThat(new ConstructorFinder(Choice.class, Object.class).findConstructor())
                .isEqualTo(Choice.class.getDeclaredConstructor(Class.class));
    }

    /**
     * Includes enclosing instance for inner classes.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void includesEnclosingInstanceForInnerClasses() throws Exception {
        assertThat(new ConstructorFinder(Inner.class).findConstructor())
                .isEqualTo(Inner.class.getDeclaredConstructor(ConstructorFinderTest.class));
    }

    /**
     * Lists only reference overloads for ambiguous null.
     */
    @Test
    void listsOnlyReferenceOverloadsForAmbiguousNull() {
        ConstructorFinder finder = new ConstructorFinder(Choice.class, (Object) null);
        assertThat(assertThrows(TooManyConstructorsFoundException.class, finder::findConstructor))
                .hasMessageContaining("java.lang.String.class").hasMessageContaining("java.lang.Class.class")
                .hasMessageNotContaining("int.class");
    }

    /**
     * Rejects missing type and unmatched arguments.
     */
    @Test
    void rejectsMissingTypeAndUnmatchedArguments() {
        assertThrows(IllegalArgumentException.class, () -> new ConstructorFinder(null));
        ConstructorFinder finder = new ConstructorFinder(Choice.class, true);
        assertThat(assertThrows(ConstructorNotFoundException.class, finder::findConstructor))
                .hasMessageContaining(Choice.class.getName());
    }

    /**
     * Accepts packed and expanded varargs.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void acceptsPackedAndExpandedVarargs() throws Exception {
        var expected = Words.class.getDeclaredConstructor(String[].class);
        assertThat(new ConstructorFinder(Words.class, (Object) new String[] { "one" }).findConstructor())
                .isEqualTo(expected);
        assertThat(new ConstructorFinder(Words.class, "one", "two", "three").findConstructor()).isEqualTo(expected);
        assertThat(new ConstructorFinder(Words.class, "one", null).findConstructor()).isEqualTo(expected);
        assertThat(new ConstructorFinder(Words.class).findConstructor()).isEqualTo(expected);
    }

    /**
     * Rejects wrong vararg type at any position.
     */
    @Test
    void rejectsWrongVarargTypeAtAnyPosition() {
        assertThrows(ConstructorNotFoundException.class,
                () -> new ConstructorFinder(Words.class, 1, "two").findConstructor());
        assertThrows(ConstructorNotFoundException.class,
                () -> new ConstructorFinder(Words.class, "one", 2, "three").findConstructor());
        assertThrows(ConstructorNotFoundException.class,
                () -> new ConstructorFinder(Words.class, "one", 2).findConstructor());
    }
}

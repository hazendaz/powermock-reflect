/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.FieldNotFoundException;
import org.powermock.reflect.internal.matcherstrategies.AllFieldsMatcherStrategy;
import org.powermock.reflect.internal.matcherstrategies.AssignableFromFieldTypeMatcherStrategy;
import org.powermock.reflect.internal.matcherstrategies.FieldAnnotationMatcherStrategy;
import org.powermock.reflect.internal.matcherstrategies.FieldMatcherStrategy;
import org.powermock.reflect.internal.matcherstrategies.FieldNameMatcherStrategy;
import org.powermock.reflect.internal.matcherstrategies.FieldTypeMatcherStrategy;

/**
 * The Class FieldMatcherTest.
 */
class FieldMatcherTest {
    /**
     * The Annotation Key.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @interface Key {
    }

    /**
     * The Annotation Value.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @interface Value {
    }

    /**
     * The Class Pair.
     */
    static class Pair {
        /** The id. */
        @Key
        int id;
        /** The text. */
        @Value
        CharSequence text;

        /**
         * Instantiates a new pair.
         */
        Pair() {
        }
    }

    /**
     * Instantiates a new field matcher test.
     */
    FieldMatcherTest() {
    }

    /**
     * Distinguishes exact and assignable field types.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void distinguishesExactAndAssignableFieldTypes() throws Exception {
        Field text = Pair.class.getDeclaredField("text");
        Field id = Pair.class.getDeclaredField("id");
        assertThat(new FieldTypeMatcherStrategy(CharSequence.class).matches(text)).isTrue();
        assertThat(new FieldTypeMatcherStrategy(String.class).matches(text)).isFalse();
        assertThat(new AssignableFromFieldTypeMatcherStrategy(String.class).matches(text)).isTrue();
        var boxed = new AssignableFromFieldTypeMatcherStrategy(Integer.class);
        assertThat(boxed.matches(id)).isTrue();
        assertThat(boxed.toString()).contains("int");
        assertThat(new AssignableFromFieldTypeMatcherStrategy(String.class).toString())
                .contains(String.class.getName());
        assertThat(new FieldNameMatcherStrategy("text").toString()).contains("text");
        assertThrows(IllegalArgumentException.class, () -> new FieldTypeMatcherStrategy(null));
    }

    /**
     * Explicit scope does not fall back to inherited field.
     */
    @Test
    void explicitScopeDoesNotFallBackToInheritedField() {
        /**
         * The Class ExtendedPair.
         */
        class ExtendedPair extends Pair {

            /**
             * Instantiates a new extended pair.
             */
            ExtendedPair() {
            }
        }
        ExtendedPair pair = new ExtendedPair();
        assertThrows(FieldNotFoundException.class,
                () -> Whitebox.setInternalState(pair, Integer.valueOf(42), ExtendedPair.class));
        Whitebox.setInternalState(pair, Integer.valueOf(42), Pair.class);
        assertThat(pair.id).isEqualTo(42);
    }

    /**
     * Describes missing fields with scope and search criteria.
     */
    @Test
    void describesMissingFieldsWithScopeAndSearchCriteria() {
        checkMissing(new FieldNameMatcherStrategy("missing"), "missing");
        checkMissing(new FieldTypeMatcherStrategy(Double.class), Double.class.getName());
        checkMissing(new AllFieldsMatcherStrategy(), "fields");
    }

    /**
     * Check missing.
     *
     * @param matcher
     *            the matcher
     * @param criterion
     *            the criterion
     */
    private static void checkMissing(FieldMatcherStrategy matcher, String criterion) {
        assertThat(assertThrows(FieldNotFoundException.class, () -> matcher.notFound(Pair.class, true)))
                .hasMessageContaining("instance").hasMessageContaining(criterion)
                .hasMessageContaining(Pair.class.getName());
        assertThat(assertThrows(FieldNotFoundException.class, () -> matcher.notFound(Pair.class, false)))
                .hasMessageContaining("static").hasMessageContaining(criterion)
                .hasMessageContaining(Pair.class.getName());
    }

    /**
     * Annotations.
     *
     * @param types
     *            the types
     *
     * @return the class
     */
    @SafeVarargs
    private static Class<? extends Annotation>[] annotations(Class<? extends Annotation>... types) {
        return types;
    }

    /**
     * Accepts an array of annotations or single annotation without extras.
     */
    @Test
    void acceptsAnArrayOfAnnotationsOrSingleAnnotationWithoutExtras() {
        Pair pair = new Pair();
        assertThat(Whitebox.getFieldsAnnotatedWith(pair, annotations(Key.class, Value.class)))
                .extracting(Field::getName).containsExactlyInAnyOrder("id", "text");
        Class<? extends Annotation>[] noExtras = null;
        assertThat(Whitebox.getFieldsAnnotatedWith(pair, Key.class, noExtras)).extracting(Field::getName)
                .containsExactly("id");
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getFieldsAnnotatedWith(pair, annotations()));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getFieldsAnnotatedWith(pair, noExtras));
    }

    /**
     * Reports all requested annotations in order.
     */
    @Test
    void reportsAllRequestedAnnotationsInOrder() {
        var matcher = new FieldAnnotationMatcherStrategy(annotations(Key.class, Value.class));
        String names = Key.class.getName() + ", " + Value.class.getName();
        assertThat(matcher.toString()).contains(names);
        assertThat(assertThrows(FieldNotFoundException.class, () -> matcher.notFound(Object.class, true)))
                .hasMessageContaining(names).hasMessageContaining(Object.class.getName());
    }

    /**
     * Reports missing field after searching hierarchy.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void reportsMissingFieldAfterSearchingHierarchy() throws Exception {
        assertThat(assertThrows(FieldNotFoundException.class, () -> Whitebox.getField(Pair.class, "missing")))
                .hasMessageContaining("missing").hasMessageContaining(Pair.class.getName());
        WhiteboxImpl.throwExceptionIfFieldWasNotFound(Pair.class, "id", Pair.class.getDeclaredField("id"));
    }
}

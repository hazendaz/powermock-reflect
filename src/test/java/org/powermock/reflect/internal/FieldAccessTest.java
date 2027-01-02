/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.exceptions.FieldNotFoundException;

/**
 * The Class FieldAccessTest.
 */
class FieldAccessTest {
    /**
     * Instantiates a new field access test.
     */
    FieldAccessTest() {
    }

    /**
     * Finds inherited field by name and type.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void findsInheritedFieldByNameAndType() throws Exception {
        Field name = Base.class.getDeclaredField("name");
        assertThat(Whitebox.getField(Entry.class, "name")).isEqualTo(name);
        assertThat(Whitebox.getFieldsOfType(new Entry(), String.class)).contains(name);
    }

    /**
     * Rejects malformed field names.
     */
    @Test
    void rejectsMalformedFieldNames() {
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(new Entry(), (String) null));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(new Entry(), ""));
        assertThrows(IllegalArgumentException.class, () -> Whitebox.getInternalState(new Entry(), " name"));
    }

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
     * The Class Base.
     */
    static class Base {
        /** The name. */
        @Key
        String name;
        /** The count. */
        static long count;

        /**
         * Instantiates a new base.
         */
        Base() {
        }
    }

    /**
     * The Class Entry.
     */
    static class Entry extends Base {
        /** The number. */
        @Value
        Integer number;
        /** The payload. */
        Object payload;
        /** The active. */
        static boolean active;

        /**
         * Instantiates a new entry.
         */
        Entry() {
        }
    }

    /**
     * Finds named fields across hierarchy.
     */
    @Test
    void findsNamedFieldsAcrossHierarchy() {
        assertThat(Whitebox.getFields(Entry.class, "number", "name")).extracting(Field::getName)
                .containsExactlyInAnyOrder("number", "name");
        assertThrows(FieldNotFoundException.class, () -> Whitebox.getFields(Entry.class, "missing", "unknown"));
        assertThrows(IllegalArgumentException.class, () -> WhiteboxImpl.getAllFields(null));
    }

    /**
     * Returns declared static fields and inherited instance fields.
     */
    @Test
    void returnsDeclaredStaticFieldsAndInheritedInstanceFields() {
        assertThat(Whitebox.getAllStaticFields(Entry.class)).extracting(Field::getName).containsExactly("active");
        assertThat(Whitebox.getAllInstanceFields(new Entry())).extracting(Field::getName)
                .containsExactlyInAnyOrder("name", "number", "payload");
    }

    /**
     * Finds fields with either runtime annotation.
     */
    @Test
    void findsFieldsWithEitherRuntimeAnnotation() {
        Entry entry = new Entry();
        assertThat(Whitebox.getFieldsAnnotatedWith(entry, Key.class)).extracting(Field::getName)
                .containsExactly("name");
        assertThat(Whitebox.getFieldsAnnotatedWith(entry, Key.class, Value.class)).extracting(Field::getName)
                .containsExactlyInAnyOrder("name", "number");
    }

    /**
     * Copies inherited fields and preserves reference identity in both directions.
     */
    @Test
    void copiesInheritedFieldsAndPreservesReferenceIdentityInBothDirections() {
        Entry source = new Entry();
        source.name = "original";
        source.number = 42;
        source.payload = new Object();
        Entry mock = new Entry();
        WhiteboxImpl.copyToMock(source, mock);
        assertThat(mock.name).isEqualTo("original");
        assertThat(mock.number).isEqualTo(42);
        assertThat(mock.payload).isSameAs(source.payload);
        mock.name = "changed";
        mock.payload = null;
        WhiteboxImpl.copyToRealObject(mock, source);
        assertThat(source.name).isEqualTo("changed");
        assertThat(source.payload).isNull();
    }

    /**
     * Resolves nested local and anonymous classes.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesNestedLocalAndAnonymousClasses() throws Exception {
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
        Object anonymous = new Object() {
        };
        assertThat(Whitebox.getInnerClassType(FieldAccessTest.class, "Entry")).isEqualTo(Entry.class);
        assertThat(Whitebox.getLocalClassType(FieldAccessTest.class, 1, "Local")).isEqualTo(Local.class);
        assertThat(Whitebox.getAnonymousInnerClassType(FieldAccessTest.class, 1)).isEqualTo(anonymous.getClass());
    }
}

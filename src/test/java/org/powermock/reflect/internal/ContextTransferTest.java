/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.matching.FieldMatchingStrategy;

/**
 * The Class ContextTransferTest.
 */
class ContextTransferTest {
    /**
     * The Class Target.
     */
    static class Target {
        /** The label. */
        static String label;
        /** The count. */
        static int count;
        /** The enabled. */
        boolean enabled;

        /**
         * Instantiates a new target.
         */
        Target() {
        }
    }

    /**
     * The Class Labels.
     */
    static class Labels {
        /** The name. */
        static String name = "sample";

        /**
         * Instantiates a new labels.
         */
        Labels() {
        }
    }

    /**
     * The Class Counts.
     */
    static class Counts {
        /** The size. */
        static int size = 7;

        /**
         * Instantiates a new counts.
         */
        Counts() {
        }
    }

    /**
     * The Class Flags.
     */
    static class Flags {
        /** The active. */
        boolean active = true;

        /**
         * Instantiates a new flags.
         */
        Flags() {
        }
    }

    /**
     * Instantiates a new context transfer test.
     */
    ContextTransferTest() {
    }

    /**
     * Merges static contexts and accepts absent additional contexts.
     */
    @Test
    void mergesStaticContextsAndAcceptsAbsentAdditionalContexts() {
        try {
            Whitebox.setInternalStateFromContext(Target.class, Labels.class, Counts.class);
            assertThat(Target.label).isEqualTo("sample");
            assertThat(Target.count).isEqualTo(7);
            Target.label = null;
            Whitebox.setInternalStateFromContext(Target.class, Labels.class, (Class<?>[]) null);
            assertThat(Target.label).isEqualTo("sample");
        } finally {
            Target.label = null;
            Target.count = 0;
        }
    }

    /**
     * Applies primary value or context without extras.
     */
    @Test
    void appliesPrimaryValueOrContextWithoutExtras() {
        Target target = new Target();
        Whitebox.setInternalStateFromContext(target, new Flags(), (Object[]) null);
        assertThat(target.enabled).isTrue();
        Whitebox.setInternalState(target, Boolean.FALSE, (Object[]) null);
        assertThat(target.enabled).isFalse();
    }

    /**
     * Requires target context and matching strategy.
     */
    @Test
    void requiresTargetContextAndMatchingStrategy() {
        Target target = new Target();
        Flags context = new Flags();
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.setInternalStateFromContext(null, context, FieldMatchingStrategy.STRICT));
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.setInternalStateFromContext(target, (Object) null, FieldMatchingStrategy.STRICT));
        assertThrows(IllegalArgumentException.class,
                () -> Whitebox.setInternalStateFromContext(target, context, (FieldMatchingStrategy) null));
    }
}

/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * The Class TypeUtilsTest.
 */
class TypeUtilsTest {
    /**
     * Instantiates a new type utils test.
     */
    TypeUtilsTest() {
    }

    /**
     * Returns typed defaults and java literals.
     */
    @Test
    void returnsTypedDefaultsAndJavaLiterals() {
        checkDefault(byte.class, (byte) 0, "(byte) 0");
        checkDefault(short.class, (short) 0, "(short) 0");
        checkDefault(int.class, 0, "0");
        checkDefault(long.class, 0L, "0L");
        checkDefault(float.class, 0.0F, "0.0F");
        checkDefault(double.class, 0.0D, "0.0D");
        checkDefault(boolean.class, false, "false");
        checkDefault(char.class, ' ', "' '");
        checkDefault(String.class, null, "null");
        checkDefault(Integer.class, null, "null");
    }

    /**
     * Check default.
     *
     * @param type
     *            the type
     * @param expected
     *            the expected
     * @param literal
     *            the literal
     */
    private static void checkDefault(Class<?> type, Object expected, String literal) {
        assertThat(TypeUtils.getDefaultValue(type)).as(type.getName()).isEqualTo(expected);
        assertThat(TypeUtils.getDefaultValueAsString(type.getName())).as(type.getName()).isEqualTo(literal);
    }

    /**
     * Uses empty string for absent type name.
     */
    @Test
    void usesEmptyStringForAbsentTypeName() {
        assertThat(TypeUtils.getDefaultValue((String) null)).isEqualTo("");
        assertThat(TypeUtils.getDefaultValueAsString(null)).isEmpty();
    }
}

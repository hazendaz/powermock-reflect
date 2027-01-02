/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.internal.primitivesupport.BoxedWrapper;
import org.powermock.reflect.internal.primitivesupport.PrimitiveWrapper;

/**
 * The Class ArgumentMatchingTest.
 */
class ArgumentMatchingTest {
    /**
     * Instantiates a new argument matching test.
     */
    ArgumentMatchingTest() {
    }

    /**
     * Varargs matching requires parameter types.
     */
    @Test
    void varargsMatchingRequiresParameterTypes() {
        Object[] values = { "value" };
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, null, values));
        ParametersMatcher matcher = new ParametersMatcher(true, null, values);
        assertThrows(IllegalArgumentException.class, () -> matcher.doesParameterTypesMatchForVarArgsInvocation(values));
    }

    /**
     * Converts only boxed parameters and preserves unknown types.
     */
    @Test
    void convertsOnlyBoxedParametersAndPreservesUnknownTypes() {
        assertThat(BoxedWrapper.hasBoxedCounterPart(int.class)).isTrue();
        assertThat(BoxedWrapper.hasBoxedCounterPart(String.class)).isFalse();
        assertThat(PrimitiveWrapper.toPrimitiveType(new Class<?>[] { Integer.class, String.class, null }))
                .containsExactly(int.class, String.class, null);
        assertThrows(IllegalArgumentException.class, () -> PrimitiveWrapper.toPrimitiveType(null));
        assertThat(WhiteboxImpl.getTypeAsPrimitiveIfWrapped(null)).isNull();
    }

    /**
     * Formats missing and partially known signatures.
     */
    @Test
    void formatsMissingAndPartiallyKnownSignatures() {
        assertThat(WhiteboxImpl.getArgumentTypesAsString((Object[]) null)).isEqualTo("<none>");
        assertThat(WhiteboxImpl.getArgumentTypesAsString((Object) new Class<?>[] { String.class, null, int.class }))
                .isEqualTo("java.lang.String, null, int");
        assertThat(WhiteboxImpl.getArgumentTypesAsString(new Class<?>[] { int.class }, "other"))
                .isEqualTo(Class[].class.getName() + ", java.lang.String");
    }

    /**
     * Distinguishes class tokens from ordinary objects.
     */
    @Test
    void distinguishesClassTokensFromOrdinaryObjects() {
        Class<?>[] signature = { Class.class };
        assertThat(WhiteboxImpl.checkArgumentTypesMatchParameterTypes(false, signature, new Object[] { "name" }))
                .isFalse();
        assertThat(new ParametersMatcher(false, signature, null).match()).isFalse();
        ParametersMatcher matcher = new ParametersMatcher(false, signature, new Object[] { String.class });
        assertThat(matcher.checkArgumentTypesMatchParameterTypes(false, signature, new Object[0])).isFalse();
        assertThrows(IllegalArgumentException.class,
                () -> matcher.checkArgumentTypesMatchParameterTypes(false, null, new Object[0]));
    }

    /**
     * Ignores nulls when comparing argument types.
     */
    @Test
    void ignoresNullsWhenComparingArgumentTypes() {
        assertThat(WhiteboxImpl.areAllArgumentsOfSameType(null)).isTrue();
        assertThat(WhiteboxImpl.areAllArgumentsOfSameType(new Object[] { 42 })).isTrue();
        assertThat(WhiteboxImpl.areAllArgumentsOfSameType(new Object[] { null, null })).isTrue();
        assertThat(WhiteboxImpl.areAllArgumentsOfSameType(new Object[] { null, "a", null, "b" })).isTrue();
        assertThat(WhiteboxImpl.areAllArgumentsOfSameType(new Object[] { null, "a", 42 })).isFalse();
    }

    /**
     * Requires both signatures but allows unknown parameter types.
     */
    @Test
    void requiresBothSignaturesButAllowsUnknownParameterTypes() {
        Class<?>[] known = { String.class };
        Class<?>[] unknown = { null };
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.checkIfParameterTypesAreSame(false, null, known));
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.checkIfParameterTypesAreSame(false, known, null));
        assertThat(WhiteboxImpl.checkIfParameterTypesAreSame(false, unknown, known)).isTrue();
        assertThat(WhiteboxImpl.checkIfParameterTypesAreSame(false, known, unknown)).isTrue();
    }

    /**
     * Matches varargs by component type after fixed parameters.
     */
    @Test
    void matchesVarargsByComponentTypeAfterFixedParameters() {
        Class<?>[] signature = { String.class, Number[].class };
        assertThat(WhiteboxImpl.checkIfParameterTypesAreSame(true, new Class<?>[] { String.class, Integer.class },
                signature)).isTrue();
        assertThat(WhiteboxImpl.checkIfParameterTypesAreSame(true, new Class<?>[] { String.class, String.class },
                signature)).isFalse();
    }

    /**
     * Rejects wrong arity and null primitives.
     */
    @Test
    void rejectsWrongArityAndNullPrimitives() {
        Class<?>[] signature = { int.class };
        assertThrows(IllegalArgumentException.class,
                () -> WhiteboxImpl.checkArgumentTypesMatchParameterTypes(false, null, new Object[0]));
        assertThat(WhiteboxImpl.checkArgumentTypesMatchParameterTypes(false, signature, new Object[0])).isFalse();
        assertThat(WhiteboxImpl.checkArgumentTypesMatchParameterTypes(false, signature, new Object[] { null }))
                .isFalse();
        assertThat(WhiteboxImpl.checkArgumentTypesMatchParameterTypes(false, new Class<?>[] { Class.class },
                new Object[] { String.class })).isTrue();
    }

    /**
     * Checks every expanded vararg including nulls.
     */
    @Test
    void checksEveryExpandedVarargIncludingNulls() {
        Class<?>[] signature = { String[].class };
        assertThat(
                WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, signature, new Object[] { "a", null }))
                        .isTrue();
        assertThat(WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, signature,
                new Object[] { "a", "b", "c" })).isTrue();
        assertThat(
                WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, signature, new Object[] { "a", 2, "c" }))
                        .isFalse();
        assertThat(WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, signature, new Object[] { "a", 2 }))
                .isFalse();
        assertThat(WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(true, signature, new Object[0])).isTrue();
        assertThat(
                WhiteboxImpl.doesParameterTypesMatchForVarArgsInvocation(false, signature, new Object[] { "a", "b" }))
                        .isFalse();
    }
}

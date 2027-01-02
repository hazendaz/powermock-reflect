/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.powermock.reflect.Whitebox;
import org.powermock.reflect.internal.primitivesupport.BoxedWrapper;
import org.powermock.reflect.internal.primitivesupport.PrimitiveWrapper;

/**
 * The Class UtilityConstructorTest.
 */
class UtilityConstructorTest {
    /**
     * Instantiates a new utility constructor test.
     */
    UtilityConstructorTest() {
    }

    /**
     * Resolves and invokes public no argument constructors.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesAndInvokesPublicNoArgumentConstructors() throws Exception {
        for (Class<?> type : new Class<?>[] { Whitebox.class, WhiteboxImpl.class, TypeUtils.class,
                PrimitiveWrapper.class, BoxedWrapper.class }) {
            var constructor = WhiteboxImpl.findDefaultConstructorOrThrowException(type);
            assertThat(constructor.canAccess(null)).as(type.getName()).isTrue();
            assertThat(constructor.newInstance()).isExactlyInstanceOf(type);
        }
    }
}

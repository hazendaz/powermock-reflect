/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package org.powermock.reflect.testclasses;

/**
 * The Class ClassWithOverriddenMethod.
 */
public class ClassWithOverriddenMethod extends ClassWithStandardMethod {

    /**
     * Instantiates a new class with overridden method.
     */
    public ClassWithOverriddenMethod() {
    }

    @Override
    public boolean myMethod(double value) {
        return true;
    }
}

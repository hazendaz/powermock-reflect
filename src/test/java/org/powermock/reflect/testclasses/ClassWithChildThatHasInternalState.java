/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package org.powermock.reflect.testclasses;

/**
 * The Class ClassWithChildThatHasInternalState.
 */
@SuppressWarnings("unused")
public class ClassWithChildThatHasInternalState extends ClassWithInternalState {

    /** The another internal state. */
    private int anotherInternalState = 42;

    /**
     * Instantiates a new class with child that has internal state.
     */
    public ClassWithChildThatHasInternalState() {
    }

}

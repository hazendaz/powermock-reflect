/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2027 Hazendaz
 */
package org.powermock.reflect.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.module.ModuleFinder;
import java.lang.reflect.InaccessibleObjectException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import javax.tools.ToolProvider;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.powermock.reflect.Whitebox;

/**
 * The Class ModuleAccessTest.
 */
class ModuleAccessTest {
    /** The type. */
    private static Class<?> type;

    /**
     * Instantiates a new module access test.
     */
    ModuleAccessTest() {
    }

    // Export a public API without opening its private members, independently of the JVM's --add-opens flags.
    /**
     * Compile module.
     *
     * @param directory
     *            the directory
     *
     * @throws Exception
     *             the exception
     */
    @BeforeAll
    static void compileModule(@TempDir Path directory) throws Exception {
        Path descriptor = Files.writeString(directory.resolve("module-info.java"),
                "module fixture { exports sample; }");
        Path source = Files.writeString(directory.resolve("Sample.java"), """
                package sample;
                public class Sample {
                    private int count;
                    private static String name;
                    public String label;
                    public int count() { return count; }
                    public void increment() { count++; }
                    public Sample() {}
                    private Sample(int count) { this.count = count; }
                    private int add(int value) { return count + value; }
                }
                """);
        Path output = Files.createDirectory(directory.resolve("classes"));
        assertThat(ToolProvider.getSystemJavaCompiler().run(null, null, null, "-proc:none", "-d", output.toString(),
                descriptor.toString(), source.toString())).isZero();
        ModuleLayer boot = ModuleLayer.boot();
        var configuration = boot.configuration().resolve(ModuleFinder.of(output), ModuleFinder.of(), Set.of("fixture"));
        ModuleLayer layer = boot.defineModulesWithOneLoader(configuration, ModuleAccessTest.class.getClassLoader());
        type = layer.findLoader("fixture").loadClass("sample.Sample");
    }

    /**
     * Copies accessible state without modifying closed fields.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void copiesAccessibleStateWithoutModifyingClosedFields() throws Exception {
        Object source = type.getConstructor().newInstance();
        Object target = type.getConstructor().newInstance();
        type.getMethod("increment").invoke(source);
        type.getField("label").set(source, "copied");
        WhiteboxImpl.copyToRealObject(source, target);
        assertThat(type.getField("label").get(target)).isEqualTo("copied");
        assertThat(type.getMethod("count").invoke(target)).isEqualTo(0);
    }

    /**
     * Distinguishes public and private constructors.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void distinguishesPublicAndPrivateConstructors() throws Exception {
        assertThat(Whitebox.invokeConstructor(type)).isInstanceOf(type);
        assertThrows(InaccessibleObjectException.class, () -> Whitebox.getConstructor(type, int.class));
        assertThrows(IllegalAccessException.class, () -> Whitebox.invokeConstructor(type, 1));
    }

    /**
     * Rejects private method lookup and invocation.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void rejectsPrivateMethodLookupAndInvocation() throws Exception {
        Object target = type.getConstructor().newInstance();
        assertThrows(IllegalStateException.class, () -> Whitebox.getMethod(type, int.class));
        assertThrows(IllegalStateException.class, () -> Whitebox.getMethod(type, "add", int.class));
        var method = type.getDeclaredMethod("add", int.class);
        assertThrows(IllegalAccessException.class, () -> WhiteboxImpl.performMethodInvocation(target, method, 1));
    }

    /**
     * Rejects inaccessible fields during lookup.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void rejectsInaccessibleFieldsDuringLookup() throws Exception {
        Object target = type.getConstructor().newInstance();
        assertThrows(IllegalStateException.class, () -> Whitebox.getField(type, "count"));
        assertThrows(IllegalStateException.class, () -> Whitebox.getInternalState(target, "count"));
        assertThrows(IllegalStateException.class, () -> Whitebox.getAllInstanceFields(target));
    }

    /**
     * Preserves access failure when declaring class is explicit.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void preservesAccessFailureWhenDeclaringClassIsExplicit() throws Exception {
        Object target = type.getConstructor().newInstance();
        assertThat(assertThrows(RuntimeException.class, () -> Whitebox.getInternalState(target, "count", type)))
                .hasCauseInstanceOf(IllegalAccessException.class);
        assertThat(assertThrows(RuntimeException.class, () -> Whitebox.getInternalState(target, int.class, type)))
                .hasCauseInstanceOf(IllegalAccessException.class);
        assertThat(assertThrows(RuntimeException.class, () -> Whitebox.setInternalState(target, "count", 1, type)))
                .hasCauseInstanceOf(IllegalAccessException.class);
        assertThat(assertThrows(RuntimeException.class, () -> Whitebox.setInternalState(target, int.class, 1, type)))
                .hasCauseInstanceOf(IllegalAccessException.class);
        assertThat(assertThrows(RuntimeException.class,
                () -> Whitebox.setInternalState(type, String.class, "changed", type)))
                        .hasCauseInstanceOf(IllegalAccessException.class);
    }
}

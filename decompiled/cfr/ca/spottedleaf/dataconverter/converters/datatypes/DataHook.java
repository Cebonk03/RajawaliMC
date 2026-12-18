/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataHook<T, R> {
    public R preHook(T var1, long var2, long var4);

    public R postHook(T var1, long var2, long var4);
}


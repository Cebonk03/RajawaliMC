/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.converters.datatypes;

public abstract class DataType<T, R> {
    public final R convertOrOriginal(T data, long fromVersion, long toVersion) {
        R replaced = this.convert(data, fromVersion, toVersion);
        if (replaced != null) {
            return replaced;
        }
        return (R)data;
    }

    public abstract R convert(T var1, long var2, long var4);
}


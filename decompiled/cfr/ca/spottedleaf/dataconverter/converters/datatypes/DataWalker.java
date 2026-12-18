/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataWalker<T> {
    public static final DataWalker<?> NO_OP = (data, fromVersion, toVersion) -> null;

    public static <T> DataWalker<T> noOp() {
        return NO_OP;
    }

    public T walk(T var1, long var2, long var4);
}


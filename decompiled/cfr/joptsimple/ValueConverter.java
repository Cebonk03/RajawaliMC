/*
 * Decompiled with CFR 0.152.
 */
package joptsimple;

public interface ValueConverter<V> {
    public V convert(String var1);

    default public String revert(Object value) {
        return String.valueOf(value);
    }

    public Class<? extends V> valueType();

    public String valuePattern();
}


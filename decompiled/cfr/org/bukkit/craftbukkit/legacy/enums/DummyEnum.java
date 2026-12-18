/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy.enums;

public final class DummyEnum
extends Enum<DummyEnum> {
    private static final /* synthetic */ DummyEnum[] $VALUES;

    public static DummyEnum[] values() {
        return (DummyEnum[])$VALUES.clone();
    }

    public static DummyEnum valueOf(String name) {
        return Enum.valueOf(DummyEnum.class, name);
    }

    private static /* synthetic */ DummyEnum[] $values() {
        return new DummyEnum[0];
    }

    static {
        $VALUES = DummyEnum.$values();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.util.StringRepresentable;

public interface SlotRange
extends StringRepresentable {
    public IntList slots();

    default public int size() {
        return this.slots().size();
    }

    public static SlotRange of(final String name, final IntList values) {
        return new SlotRange(){
            private static transient /* synthetic */ String VuKAGZMZaW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public IntList slots() {
                return values;
            }

            @Override
            public String getSerializedName() {
                return name;
            }

            public String toString() {
                return name;
            }
        };
    }
}


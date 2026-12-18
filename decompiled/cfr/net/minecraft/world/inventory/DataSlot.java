/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import net.minecraft.world.inventory.ContainerData;

public abstract class DataSlot {
    private int prevValue;

    public static DataSlot forContainer(final ContainerData data, final int index) {
        return new DataSlot(){
            private static transient /* synthetic */ String TerFOgvzQG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public int get() {
                return data.get(index);
            }

            @Override
            public void set(int value) {
                data.set(index, value);
            }
        };
    }

    public static DataSlot shared(final int[] data, final int index) {
        return new DataSlot(){
            private static transient /* synthetic */ String nPNThTWwUW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public int get() {
                return data[index];
            }

            @Override
            public void set(int value) {
                data[index] = value;
            }
        };
    }

    public static DataSlot standalone() {
        return new DataSlot(){
            private int value;
            private static transient /* synthetic */ String zDlPbPMTAy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public int get() {
                return this.value;
            }

            @Override
            public void set(int value) {
                this.value = value;
            }
        };
    }

    public abstract int get();

    public abstract void set(int var1);

    public boolean checkAndClearUpdateFlag() {
        int i = this.get();
        boolean flag = i != this.prevValue;
        this.prevValue = i;
        return flag;
    }
}


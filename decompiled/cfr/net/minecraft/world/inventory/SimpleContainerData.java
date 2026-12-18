/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import net.minecraft.world.inventory.ContainerData;

public class SimpleContainerData
implements ContainerData {
    private final int[] ints;
    private static transient /* synthetic */ String WJfjKISpLb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleContainerData(int size) {
        this.ints = new int[size];
    }

    @Override
    public int get(int index) {
        return this.ints[index];
    }

    @Override
    public void set(int index, int value) {
        this.ints[index] = value;
    }

    @Override
    public int getCount() {
        return this.ints.length;
    }
}


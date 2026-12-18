// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

public class SimpleContainerData implements ContainerData
{
    private final int[] ints;
    
    public SimpleContainerData(final int size) {
        this.ints = new int[size];
    }
    
    @Override
    public int get(final int index) {
        return this.ints[index];
    }
    
    @Override
    public void set(final int index, final int value) {
        this.ints[index] = value;
    }
    
    @Override
    public int getCount() {
        return this.ints.length;
    }
}

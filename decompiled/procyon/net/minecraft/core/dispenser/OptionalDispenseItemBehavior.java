// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

public abstract class OptionalDispenseItemBehavior extends DefaultDispenseItemBehavior
{
    private boolean success;
    
    public OptionalDispenseItemBehavior() {
        this.success = true;
    }
    
    public boolean isSuccess() {
        return this.success;
    }
    
    public void setSuccess(final boolean success) {
        this.success = success;
    }
    
    @Override
    protected void playSound(final BlockSource blockSource) {
        blockSource.level().levelEvent(this.isSuccess() ? 1000 : 1001, blockSource.pos(), 0);
    }
}

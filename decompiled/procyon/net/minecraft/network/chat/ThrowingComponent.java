// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

public class ThrowingComponent extends Exception
{
    private final Component component;
    
    public ThrowingComponent(final Component component) {
        super(component.getString());
        this.component = component;
    }
    
    public ThrowingComponent(final Component component, final Throwable cause) {
        super(component.getString(), cause);
        this.component = component;
    }
    
    public Component getComponent() {
        return this.component;
    }
}

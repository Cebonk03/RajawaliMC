// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.log;

import java.util.logging.LogManager;

public class CustomLogManager extends LogManager
{
    private static CustomLogManager instance;
    
    public CustomLogManager() {
        CustomLogManager.instance = this;
    }
    
    @Override
    public void reset() {
    }
    
    private void superReset() {
        super.reset();
    }
    
    public static void forceReset() {
        if (CustomLogManager.instance != null) {
            CustomLogManager.instance.superReset();
        }
    }
}

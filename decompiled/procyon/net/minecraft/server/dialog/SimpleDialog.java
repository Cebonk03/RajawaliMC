// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import java.util.List;
import com.mojang.serialization.MapCodec;

public interface SimpleDialog extends Dialog
{
    MapCodec<? extends SimpleDialog> codec();
    
    List<ActionButton> mainActions();
}

// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.event;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.examination.Examinable;

public interface DataComponentValue extends Examinable
{
    default DataComponentValue.Removed removed() {
        return (DataComponentValue.Removed)RemovedDataComponentValueImpl.REMOVED;
    }
    
    public interface TagSerializable extends DataComponentValue
    {
        @NotNull
        BinaryTagHolder asBinaryTag();
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands.data;

import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;

public interface DataAccessor
{
    void setData(final CompoundTag p0) throws CommandSyntaxException;
    
    CompoundTag getData() throws CommandSyntaxException;
    
    Component getModifiedSuccess();
    
    Component getPrintSuccess(final Tag p0);
    
    Component getPrintSuccess(final NbtPathArgument.NbtPath p0, final double p1, final int p2);
}

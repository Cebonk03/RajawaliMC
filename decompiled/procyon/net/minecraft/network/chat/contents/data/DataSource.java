// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.data;

import com.mojang.serialization.MapCodec;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;

public interface DataSource
{
    Stream<CompoundTag> getData(final CommandSourceStack p0) throws CommandSyntaxException;
    
    MapCodec<? extends DataSource> codec();
}

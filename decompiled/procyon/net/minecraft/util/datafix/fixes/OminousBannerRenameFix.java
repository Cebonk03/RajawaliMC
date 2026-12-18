// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import net.minecraft.util.Util;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class OminousBannerRenameFix extends ItemStackTagFix
{
    public OminousBannerRenameFix(final Schema schema) {
        super(schema, "OminousBannerRenameFix", string -> string.equals("minecraft:white_banner"));
    }
    
    private <T> Dynamic<T> fixItemStackTag(final Dynamic<T> data) {
        return data.update("display", dynamic -> dynamic.update("Name", dynamic1 -> {
            final Optional<String> optional = dynamic1.asString().result();
            return optional.isPresent() ? dynamic1.createString(optional.get().replace("\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\"")) : dynamic1;
        }));
    }
    
    @Override
    protected Typed<?> fixItemStackTag(final Typed<?> data) {
        return Util.writeAndReadTypedOrThrow(data, (Type<?>)data.getType(), this::fixItemStackTag);
    }
}

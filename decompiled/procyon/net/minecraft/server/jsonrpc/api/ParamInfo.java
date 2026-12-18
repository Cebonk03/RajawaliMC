// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

record ParamInfo<Param>(String name, Schema<Param> schema, boolean required) {
    public ParamInfo(final String name, final Schema<Param> schema) {
        this(name, schema, true);
    }
    
    public static <Param> MapCodec<ParamInfo<Param>> typedCodec() {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("name").forGetter(ParamInfo::name), Schema.typedCodec().fieldOf("schema").forGetter(ParamInfo::schema), Codec.BOOL.fieldOf("required").forGetter(ParamInfo::required)).apply(instance, ParamInfo::new));
    }
}

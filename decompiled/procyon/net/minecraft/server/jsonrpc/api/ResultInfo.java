// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;

record ResultInfo<Result>(String name, Schema<Result> schema) {
    public static <Result> Codec<ResultInfo<Result>> typedCodec() {
        return RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("name").forGetter(ResultInfo::name), Schema.typedCodec().fieldOf("schema").forGetter(ResultInfo::schema)).apply(instance, ResultInfo::new));
    }
}

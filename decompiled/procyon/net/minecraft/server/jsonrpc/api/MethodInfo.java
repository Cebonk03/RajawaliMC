// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;

record MethodInfo<Params, Result>(String description, Optional<ParamInfo<Params>> params, Optional<ResultInfo<Result>> result) {
    public MethodInfo(final String description, final ParamInfo<Params> param, final ResultInfo<Result> result) {
        this(description, Optional.ofNullable(param), Optional.ofNullable(result));
    }
    
    private static <Params> Optional<ParamInfo<Params>> toOptional(final List<ParamInfo<Params>> params) {
        return (Optional<ParamInfo<Params>>)(params.isEmpty() ? Optional.empty() : Optional.of(params.getFirst()));
    }
    
    private static <Params> List<ParamInfo<Params>> toList(final Optional<ParamInfo<Params>> param) {
        return (List<ParamInfo<Params>>)(param.isPresent() ? List.of(param.get()) : List.of());
    }
    
    private static <Params> Codec<Optional<ParamInfo<Params>>> paramsTypedCodec() {
        return ParamInfo.typedCodec().codec().listOf().xmap((Function<? super List<ParamInfo<Object>>, ? extends Optional<ParamInfo<Params>>>)MethodInfo::toOptional, (Function<? super Optional<ParamInfo<Params>>, ? extends List<ParamInfo<Object>>>)MethodInfo::toList);
    }
    
    static <Params, Result> MapCodec<MethodInfo<Params, Result>> typedCodec() {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("description").forGetter(MethodInfo::description), paramsTypedCodec().fieldOf("params").forGetter(MethodInfo::params), ResultInfo.typedCodec().optionalFieldOf("result").forGetter(MethodInfo::result)).apply(instance, MethodInfo::new));
    }
    
    public Named<Params, Result> named(final Identifier name) {
        return new Named<Params, Result>(name, this);
    }
    
    record Named<Params, Result>(Identifier name, MethodInfo<Params, Result> contents) {
        public static final Codec<Named<?, ?>> CODEC;
        
        public static <Params, Result> Codec<Named<Params, Result>> typedCodec() {
            return RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("name").forGetter(Named::name), MethodInfo.typedCodec().forGetter(Named::contents)).apply(instance, Named::new));
        }
        
        static {
            CODEC = typedCodec();
        }
    }
}

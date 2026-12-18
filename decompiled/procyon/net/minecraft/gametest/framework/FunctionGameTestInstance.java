// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.util.function.Function;
import net.minecraft.core.Holder;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;

public class FunctionGameTestInstance extends GameTestInstance
{
    public static final MapCodec<FunctionGameTestInstance> CODEC;
    private final ResourceKey<Consumer<GameTestHelper>> function;
    
    public FunctionGameTestInstance(final ResourceKey<Consumer<GameTestHelper>> function, final TestData<Holder<TestEnvironmentDefinition>> info) {
        super(info);
        this.function = function;
    }
    
    @Override
    public void run(final GameTestHelper helper) {
        helper.getLevel().registryAccess().get(this.function).map((Function<? super Holder.Reference<Consumer<GameTestHelper>>, ? extends Consumer<GameTestHelper>>)Holder.Reference::value).orElseThrow(() -> new IllegalStateException("Trying to access missing test function: " + String.valueOf(this.function.identifier()))).accept(helper);
    }
    
    private ResourceKey<Consumer<GameTestHelper>> function() {
        return this.function;
    }
    
    @Override
    public MapCodec<FunctionGameTestInstance> codec() {
        return FunctionGameTestInstance.CODEC;
    }
    
    @Override
    protected MutableComponent typeDescription() {
        return Component.translatable("test_instance.type.function");
    }
    
    @Override
    public Component describe() {
        return this.describeType().append(this.descriptionRow("test_instance.description.function", this.function.identifier().toString())).append(this.describeInfo());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.TEST_FUNCTION).fieldOf("function").forGetter(FunctionGameTestInstance::function), TestData.CODEC.forGetter(GameTestInstance::info)).apply(instance, FunctionGameTestInstance::new));
    }
}

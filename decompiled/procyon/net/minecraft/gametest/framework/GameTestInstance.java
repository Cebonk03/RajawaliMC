// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public abstract class GameTestInstance
{
    public static final Codec<GameTestInstance> DIRECT_CODEC;
    private final TestData<Holder<TestEnvironmentDefinition>> info;
    
    public static MapCodec<? extends GameTestInstance> bootstrap(final Registry<MapCodec<? extends GameTestInstance>> registry) {
        register(registry, "block_based", BlockBasedTestInstance.CODEC);
        return register(registry, "function", FunctionGameTestInstance.CODEC);
    }
    
    private static MapCodec<? extends GameTestInstance> register(final Registry<MapCodec<? extends GameTestInstance>> registry, final String name, final MapCodec<? extends GameTestInstance> codec) {
        return Registry.register(registry, ResourceKey.create((ResourceKey<? extends Registry<MapCodec<? extends GameTestInstance>>>)Registries.TEST_INSTANCE_TYPE, Identifier.withDefaultNamespace(name)), codec);
    }
    
    protected GameTestInstance(final TestData<Holder<TestEnvironmentDefinition>> info) {
        this.info = info;
    }
    
    public abstract void run(final GameTestHelper p0);
    
    public abstract MapCodec<? extends GameTestInstance> codec();
    
    public Holder<TestEnvironmentDefinition> batch() {
        return this.info.environment();
    }
    
    public Identifier structure() {
        return this.info.structure();
    }
    
    public int maxTicks() {
        return this.info.maxTicks();
    }
    
    public int setupTicks() {
        return this.info.setupTicks();
    }
    
    public boolean required() {
        return this.info.required();
    }
    
    public boolean manualOnly() {
        return this.info.manualOnly();
    }
    
    public int maxAttempts() {
        return this.info.maxAttempts();
    }
    
    public int requiredSuccesses() {
        return this.info.requiredSuccesses();
    }
    
    public boolean skyAccess() {
        return this.info.skyAccess();
    }
    
    public Rotation rotation() {
        return this.info.rotation();
    }
    
    protected TestData<Holder<TestEnvironmentDefinition>> info() {
        return this.info;
    }
    
    protected abstract MutableComponent typeDescription();
    
    public Component describe() {
        return this.describeType().append(this.describeInfo());
    }
    
    protected MutableComponent describeType() {
        return this.descriptionRow("test_instance.description.type", this.typeDescription());
    }
    
    protected Component describeInfo() {
        return this.descriptionRow("test_instance.description.structure", this.info.structure().toString()).append(this.descriptionRow("test_instance.description.batch", this.info.environment().getRegisteredName()));
    }
    
    protected MutableComponent descriptionRow(final String translationKey, final String name) {
        return this.descriptionRow(translationKey, Component.literal(name));
    }
    
    protected MutableComponent descriptionRow(final String translationKey, final MutableComponent name) {
        return Component.translatable(translationKey, name.withStyle(ChatFormatting.BLUE)).append(Component.literal("\n"));
    }
    
    static {
        DIRECT_CODEC = BuiltInRegistries.TEST_INSTANCE_TYPE.byNameCodec().dispatch((Function<? super GameTestInstance, ? extends MapCodec<? extends GameTestInstance>>)GameTestInstance::codec, mapCodec -> mapCodec);
    }
}

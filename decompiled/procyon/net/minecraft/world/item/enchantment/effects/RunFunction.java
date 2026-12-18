// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import com.mojang.logging.LogUtils;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;
import net.minecraft.resources.Identifier;

record RunFunction(Identifier function) implements EnchantmentEntityEffect {
    private static final Logger LOGGER;
    public static final MapCodec<RunFunction> CODEC;
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        final MinecraftServer server = level.getServer();
        final ServerFunctionManager functions = server.getFunctions();
        final Optional<CommandFunction<CommandSourceStack>> optional = functions.get(this.function);
        if (optional.isPresent()) {
            final CommandSourceStack commandSourceStack = server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput().withEntity(entity).withLevel(level).withPosition(origin).withRotation(entity.getRotationVector());
            functions.execute(optional.get(), commandSourceStack);
        }
        else {
            RunFunction.LOGGER.error("Enchantment run_function effect failed for non-existent function {}", this.function);
        }
    }
    
    @Override
    public MapCodec<RunFunction> codec() {
        return RunFunction.CODEC;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("function").forGetter(RunFunction::function)).apply(instance, RunFunction::new));
    }
}

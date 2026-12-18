// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class WebBlock extends Block
{
    public static final MapCodec<WebBlock> CODEC;
    
    public MapCodec<WebBlock> codec() {
        return WebBlock.CODEC;
    }
    
    public WebBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        Vec3 vec3 = new Vec3(0.25, 0.05000000074505806, 0.25);
        if (entity instanceof final LivingEntity livingEntity) {
            if (livingEntity.hasEffect(MobEffects.WEAVING)) {
                vec3 = new Vec3(0.5, 0.25, 0.5);
            }
        }
        entity.makeStuckInBlock(state, vec3);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WebBlock::new);
    }
}

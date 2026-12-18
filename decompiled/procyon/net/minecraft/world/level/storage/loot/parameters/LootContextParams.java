// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.parameters;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.context.ContextKey;

public class LootContextParams
{
    public static final ContextKey<Entity> THIS_ENTITY;
    public static final ContextKey<Entity> INTERACTING_ENTITY;
    public static final ContextKey<Entity> TARGET_ENTITY;
    public static final ContextKey<Player> LAST_DAMAGE_PLAYER;
    public static final ContextKey<DamageSource> DAMAGE_SOURCE;
    public static final ContextKey<Entity> ATTACKING_ENTITY;
    public static final ContextKey<Entity> DIRECT_ATTACKING_ENTITY;
    public static final ContextKey<Vec3> ORIGIN;
    public static final ContextKey<BlockState> BLOCK_STATE;
    public static final ContextKey<BlockEntity> BLOCK_ENTITY;
    public static final ContextKey<ItemStack> TOOL;
    public static final ContextKey<Float> EXPLOSION_RADIUS;
    public static final ContextKey<Integer> ENCHANTMENT_LEVEL;
    public static final ContextKey<Boolean> ENCHANTMENT_ACTIVE;
    
    static {
        THIS_ENTITY = ContextKey.vanilla("this_entity");
        INTERACTING_ENTITY = ContextKey.vanilla("interacting_entity");
        TARGET_ENTITY = ContextKey.vanilla("target_entity");
        LAST_DAMAGE_PLAYER = ContextKey.vanilla("last_damage_player");
        DAMAGE_SOURCE = ContextKey.vanilla("damage_source");
        ATTACKING_ENTITY = ContextKey.vanilla("attacking_entity");
        DIRECT_ATTACKING_ENTITY = ContextKey.vanilla("direct_attacking_entity");
        ORIGIN = ContextKey.vanilla("origin");
        BLOCK_STATE = ContextKey.vanilla("block_state");
        BLOCK_ENTITY = ContextKey.vanilla("block_entity");
        TOOL = ContextKey.vanilla("tool");
        EXPLOSION_RADIUS = ContextKey.vanilla("explosion_radius");
        ENCHANTMENT_LEVEL = ContextKey.vanilla("enchantment_level");
        ENCHANTMENT_ACTIVE = ContextKey.vanilla("enchantment_active");
    }
}

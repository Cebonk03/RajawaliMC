// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.util.HashMap;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.core.particles.BlockParticleOption;
import org.bukkit.block.data.BlockData;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.PositionSource;
import org.bukkit.Location;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import org.bukkit.craftbukkit.entity.CraftEntity;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import org.bukkit.Vibration;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.TrailParticleOption;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Color;
import net.minecraft.core.particles.SpellParticleOption;
import org.bukkit.craftbukkit.legacy.FieldRename;
import java.util.function.BiFunction;
import java.util.Map;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;
import net.minecraft.core.particles.ParticleOptions;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.google.common.base.Preconditions;
import org.bukkit.Particle;
import net.minecraft.core.particles.ParticleType;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Keyed;

public abstract class CraftParticle<D> implements Keyed
{
    private static final Registry<CraftParticle<?>> CRAFT_PARTICLE_REGISTRY;
    private final NamespacedKey key;
    private final ParticleType<?> particle;
    private final Class<D> clazz;
    
    public static Particle minecraftToBukkit(final ParticleType<?> minecraft) {
        Preconditions.checkArgument(minecraft != null);
        final net.minecraft.core.Registry<ParticleType<?>> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends net.minecraft.core.Registry<ParticleType<?>>>)Registries.PARTICLE_TYPE);
        final Particle bukkit = Registry.PARTICLE_TYPE.get(CraftNamespacedKey.fromMinecraft(registry.getResourceKey(minecraft).orElseThrow().identifier()));
        Preconditions.checkArgument(bukkit != null);
        return bukkit;
    }
    
    public static ParticleType<?> bukkitToMinecraft(final Particle bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return CraftRegistry.getMinecraftRegistry((ResourceKey<? extends net.minecraft.core.Registry<ParticleType<?>>>)Registries.PARTICLE_TYPE).getOptional(CraftNamespacedKey.toMinecraft(bukkit.getKey())).orElseThrow();
    }
    
    public static <D> ParticleOptions createParticleParam(final Particle particle, D data) {
        Preconditions.checkArgument(particle != null, (Object)"particle cannot be null");
        data = convertLegacy(data);
        if (particle.getDataType() != Void.class) {
            Preconditions.checkArgument(data != null, "missing required data %s", particle.getDataType());
        }
        if (data != null) {
            Preconditions.checkArgument(particle.getDataType().isInstance(data), "data (%s) should be %s", data.getClass(), particle.getDataType());
        }
        final CraftParticle<D> craftParticle = (CraftParticle<D>)CraftParticle.CRAFT_PARTICLE_REGISTRY.get(particle.getKey());
        Preconditions.checkArgument(craftParticle != null);
        return craftParticle.createParticleParam(data);
    }
    
    public static <T> T convertLegacy(final T object) {
        if (object instanceof final MaterialData mat) {
            return (T)CraftBlockData.fromData(CraftMagicNumbers.getBlock(mat));
        }
        return object;
    }
    
    public CraftParticle(final NamespacedKey key, final ParticleType<?> particle, final Class<D> clazz) {
        this.key = key;
        this.particle = particle;
        this.clazz = clazz;
    }
    
    public ParticleType<?> getHandle() {
        return this.particle;
    }
    
    public abstract ParticleOptions createParticleParam(final D p0);
    
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    static {
        CRAFT_PARTICLE_REGISTRY = new CraftParticleRegistry(CraftRegistry.getMinecraftRegistry((ResourceKey<? extends net.minecraft.core.Registry<ParticleType<?>>>)Registries.PARTICLE_TYPE));
    }
    
    public static class CraftParticleRegistry extends CraftRegistry<CraftParticle<?>, ParticleType<?>>
    {
        private static final Map<NamespacedKey, BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>> PARTICLE_MAP;
        private static final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> VOID_FUNCTION;
        
        private static void add(final String name, final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> function) {
            CraftParticleRegistry.PARTICLE_MAP.put(NamespacedKey.fromString(name), function);
        }
        
        public CraftParticleRegistry(final net.minecraft.core.Registry<ParticleType<?>> minecraftRegistry) {
            super(CraftParticle.class, minecraftRegistry, CraftParticleRegistry::createBukkit, FieldRename.PARTICLE_TYPE_RENAME);
        }
        
        public static CraftParticle<?> createBukkit(final NamespacedKey namespacedKey, final ParticleType<?> particle) {
            if (particle == null) {
                return null;
            }
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> function = CraftParticleRegistry.PARTICLE_MAP.getOrDefault(namespacedKey, CraftParticleRegistry.VOID_FUNCTION);
            return function.apply(namespacedKey, particle);
        }
        
        static {
            PARTICLE_MAP = new HashMap<NamespacedKey, BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>>();
            VOID_FUNCTION = ((name, particle) -> new CraftParticle<Void>(name, particle, Void.class) {
                @Override
                public ParticleOptions createParticleParam(final Void data) {
                    return (SimpleParticleType)this.getHandle();
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> dustOptionsFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Particle.DustOptions>(name, particle, Particle.DustOptions.class) {
                @Override
                public ParticleOptions createParticleParam(final Particle.DustOptions data) {
                    final Color color = data.getColor();
                    return new DustParticleOptions(color.asRGB(), data.getSize());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> itemStackFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<ItemStack>(name, particle, ItemStack.class) {
                @Override
                public ParticleOptions createParticleParam(final ItemStack data) {
                    return new ItemParticleOption((ParticleType<ItemParticleOption>)this.getHandle(), CraftItemStack.asNMSCopy(data));
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> blockDataFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<BlockData>(name, particle, BlockData.class) {
                @Override
                public ParticleOptions createParticleParam(final BlockData data) {
                    return new BlockParticleOption((ParticleType<BlockParticleOption>)this.getHandle(), ((CraftBlockData)data).getState());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> dustTransitionFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Particle.DustTransition>(name, particle, Particle.DustTransition.class) {
                @Override
                public ParticleOptions createParticleParam(final Particle.DustTransition data) {
                    final Color from = data.getColor();
                    final Color to = data.getToColor();
                    return new DustColorTransitionOptions(from.asRGB(), to.asRGB(), data.getSize());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> vibrationFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Vibration>(name, particle, Vibration.class) {
                @Override
                public ParticleOptions createParticleParam(final Vibration data) {
                    PositionSource source;
                    if (data.getDestination() instanceof final Vibration.Destination.BlockDestination blockDestination2) {
                        final Location destination = blockDestination2.getLocation();
                        source = new BlockPositionSource(CraftLocation.toBlockPosition(destination));
                    }
                    else {
                        if (!(data.getDestination() instanceof Vibration.Destination.EntityDestination)) {
                            throw new IllegalArgumentException("Unknown vibration destination " + String.valueOf(data.getDestination()));
                        }
                        final Entity destination2 = ((CraftEntity)((Vibration.Destination.EntityDestination)data.getDestination()).getEntity()).getHandle();
                        source = new EntityPositionSource(destination2, destination2.getEyeHeight());
                    }
                    return new VibrationParticleOption(source, data.getArrivalTime());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> sculkFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Float>(name, particle, Float.class) {
                @Override
                public ParticleOptions createParticleParam(final Float data) {
                    return new SculkChargeParticleOptions(data);
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> powerFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Float>(name, particle, Float.class) {
                final /* synthetic */ ParticleType val$particle;
                
                @Override
                public ParticleOptions createParticleParam(final Float data) {
                    return PowerParticleOption.create(particle, data);
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> integerFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Integer>(name, particle, Integer.class) {
                @Override
                public ParticleOptions createParticleParam(final Integer data) {
                    return new ShriekParticleOption(data);
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> colorFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Color>(name, particle, Color.class) {
                final /* synthetic */ ParticleType val$particle;
                
                @Override
                public ParticleOptions createParticleParam(final Color color) {
                    return ColorParticleOption.create(particle, color.asARGB());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> trailFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Particle.Trail>(name, particle, Particle.Trail.class) {
                @Override
                public ParticleOptions createParticleParam(final Particle.Trail data) {
                    return new TrailParticleOption(CraftLocation.toVec3(data.getTarget()), data.getColor().asRGB(), data.getDuration());
                }
            });
            final BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>> spellFunction = (BiFunction<NamespacedKey, ParticleType<?>, CraftParticle<?>>)((name, particle) -> new CraftParticle<Particle.Spell>(name, particle, Particle.Spell.class) {
                final /* synthetic */ ParticleType val$particle;
                
                @Override
                public ParticleOptions createParticleParam(final Particle.Spell data) {
                    final Color color = data.getColor();
                    final float power = data.getPower();
                    return SpellParticleOption.create(particle, color.asARGB(), power);
                }
            });
            add("dust", dustOptionsFunction);
            add("item", itemStackFunction);
            add("block", blockDataFunction);
            add("falling_dust", blockDataFunction);
            add("dust_color_transition", dustTransitionFunction);
            add("vibration", vibrationFunction);
            add("sculk_charge", sculkFunction);
            add("dragon_breath", powerFunction);
            add("shriek", integerFunction);
            add("block_marker", blockDataFunction);
            add("entity_effect", colorFunction);
            add("tinted_leaves", colorFunction);
            add("flash", colorFunction);
            add("dust_pillar", blockDataFunction);
            add("block_crumble", blockDataFunction);
            add("trail", trailFunction);
            add("effect", spellFunction);
            add("instant_effect", spellFunction);
        }
    }
}

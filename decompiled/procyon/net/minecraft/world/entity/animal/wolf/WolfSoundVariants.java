// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.wolf;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.core.RegistryAccess;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class WolfSoundVariants
{
    public static final ResourceKey<WolfSoundVariant> CLASSIC;
    public static final ResourceKey<WolfSoundVariant> PUGLIN;
    public static final ResourceKey<WolfSoundVariant> SAD;
    public static final ResourceKey<WolfSoundVariant> ANGRY;
    public static final ResourceKey<WolfSoundVariant> GRUMPY;
    public static final ResourceKey<WolfSoundVariant> BIG;
    public static final ResourceKey<WolfSoundVariant> CUTE;
    
    private static ResourceKey<WolfSoundVariant> createKey(final SoundSet soundSet) {
        return ResourceKey.create((ResourceKey<? extends Registry<WolfSoundVariant>>)Registries.WOLF_SOUND_VARIANT, Identifier.withDefaultNamespace(soundSet.getIdentifier()));
    }
    
    public static void bootstrap(final BootstrapContext<WolfSoundVariant> context) {
        register(context, WolfSoundVariants.CLASSIC, SoundSet.CLASSIC);
        register(context, WolfSoundVariants.PUGLIN, SoundSet.PUGLIN);
        register(context, WolfSoundVariants.SAD, SoundSet.SAD);
        register(context, WolfSoundVariants.ANGRY, SoundSet.ANGRY);
        register(context, WolfSoundVariants.GRUMPY, SoundSet.GRUMPY);
        register(context, WolfSoundVariants.BIG, SoundSet.BIG);
        register(context, WolfSoundVariants.CUTE, SoundSet.CUTE);
    }
    
    private static void register(final BootstrapContext<WolfSoundVariant> context, final ResourceKey<WolfSoundVariant> key, final SoundSet soundSet) {
        context.register(key, SoundEvents.WOLF_SOUNDS.get(soundSet));
    }
    
    public static Holder<WolfSoundVariant> pickRandomSoundVariant(final RegistryAccess registryAccess, final RandomSource random) {
        return (Holder)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WOLF_SOUND_VARIANT).getRandom(random).orElseThrow();
    }
    
    static {
        CLASSIC = createKey(SoundSet.CLASSIC);
        PUGLIN = createKey(SoundSet.PUGLIN);
        SAD = createKey(SoundSet.SAD);
        ANGRY = createKey(SoundSet.ANGRY);
        GRUMPY = createKey(SoundSet.GRUMPY);
        BIG = createKey(SoundSet.BIG);
        CUTE = createKey(SoundSet.CUTE);
    }
    
    public enum SoundSet
    {
        CLASSIC("classic", ""), 
        PUGLIN("puglin", "_puglin"), 
        SAD("sad", "_sad"), 
        ANGRY("angry", "_angry"), 
        GRUMPY("grumpy", "_grumpy"), 
        BIG("big", "_big"), 
        CUTE("cute", "_cute");
        
        private final String identifier;
        private final String soundEventSuffix;
        
        private SoundSet(final String identifier, final String soundEventSuffix) {
            this.identifier = identifier;
            this.soundEventSuffix = soundEventSuffix;
        }
        
        public String getIdentifier() {
            return this.identifier;
        }
        
        public String getSoundEventSuffix() {
            return this.soundEventSuffix;
        }
    }
}

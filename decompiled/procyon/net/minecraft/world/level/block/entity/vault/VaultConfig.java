// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.vault;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.entity.trialspawner.PlayerDetector;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;

record VaultConfig(ResourceKey<LootTable> lootTable, double activationRange, double deactivationRange, ItemStack keyItem, Optional<ResourceKey<LootTable>> overrideLootTableToDisplay, PlayerDetector playerDetector, PlayerDetector.EntitySelector entitySelector) {
    static final String TAG_NAME = "config";
    static VaultConfig DEFAULT;
    static Codec<VaultConfig> CODEC;
    
    private VaultConfig {
        this(BuiltInLootTables.TRIAL_CHAMBERS_REWARD, 4.0, 4.5, new ItemStack(Items.TRIAL_KEY), Optional.empty(), PlayerDetector.INCLUDING_CREATIVE_PLAYERS, PlayerDetector.EntitySelector.SELECT_FROM_LEVEL);
    }
    
    public VaultConfig(final ResourceKey<LootTable> lootTable, final double activationRange, final double deactivationRange, final ItemStack keyItem, final Optional<ResourceKey<LootTable>> overrideLootTableToDisplay) {
        this(lootTable, activationRange, deactivationRange, keyItem, overrideLootTableToDisplay, VaultConfig.DEFAULT.playerDetector(), VaultConfig.DEFAULT.entitySelector());
    }
    
    public PlayerDetector playerDetector() {
        return SharedConstants.DEBUG_VAULT_DETECTS_SHEEP_AS_PLAYERS ? PlayerDetector.SHEEP : this.playerDetector;
    }
    
    private DataResult<VaultConfig> validate() {
        return (this.activationRange > this.deactivationRange) ? DataResult.error(() -> "Activation range must (" + this.activationRange + ") be less or equal to deactivation range (" + this.deactivationRange) : DataResult.success(this);
    }
    
    static {
        VaultConfig.DEFAULT = new VaultConfig();
        VaultConfig.CODEC = RecordCodecBuilder.create(instance -> instance.group(LootTable.KEY_CODEC.lenientOptionalFieldOf("loot_table", VaultConfig.DEFAULT.lootTable()).forGetter(VaultConfig::lootTable), Codec.DOUBLE.lenientOptionalFieldOf("activation_range", VaultConfig.DEFAULT.activationRange()).forGetter(VaultConfig::activationRange), Codec.DOUBLE.lenientOptionalFieldOf("deactivation_range", VaultConfig.DEFAULT.deactivationRange()).forGetter(VaultConfig::deactivationRange), ItemStack.lenientOptionalFieldOf("key_item").forGetter(VaultConfig::keyItem), LootTable.KEY_CODEC.lenientOptionalFieldOf("override_loot_table_to_display").forGetter(VaultConfig::overrideLootTableToDisplay)).apply(instance, VaultConfig::new)).validate(VaultConfig::validate);
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.enchantments;

@Deprecated(forRemoval = true, since = "1.20.5")
public enum EnchantmentRarity
{
    COMMON(10), 
    UNCOMMON(5), 
    RARE(2), 
    VERY_RARE(1);
    
    private final int weight;
    
    private EnchantmentRarity(final int weight) {
        this.weight = weight;
    }
    
    public int getWeight() {
        return this.weight;
    }
}

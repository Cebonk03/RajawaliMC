// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.function.Function;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.util.Handleable;

record PaperUseCooldown(net.minecraft.world.item.component.UseCooldown impl) implements UseCooldown, Handleable<net.minecraft.world.item.component.UseCooldown> {
    @Override
    public net.minecraft.world.item.component.UseCooldown getHandle() {
        return this.impl;
    }
    
    @Override
    public float seconds() {
        return this.impl.seconds();
    }
    
    @Override
    public Key cooldownGroup() {
        return this.impl.cooldownGroup().map((Function<? super Identifier, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final float seconds;
        private Optional<Identifier> cooldownGroup;
        
        BuilderImpl(final float seconds) {
            this.cooldownGroup = Optional.empty();
            this.seconds = seconds;
        }
        
        @Override
        public Builder cooldownGroup(final Key key) {
            this.cooldownGroup = Optional.ofNullable(key).map((Function<? super Key, ? extends Identifier>)PaperAdventure::asVanilla);
            return this;
        }
        
        @Override
        public UseCooldown build() {
            return new PaperUseCooldown(new net.minecraft.world.item.component.UseCooldown(this.seconds, this.cooldownGroup));
        }
    }
}

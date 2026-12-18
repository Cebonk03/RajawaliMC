// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.util.List;
import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import java.util.function.Function;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.Pack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperDatapack extends PaperDiscoveredDatapack implements Datapack
{
    private final Pack pack;
    private final boolean enabled;
    
    PaperDatapack(final Pack pack, final boolean enabled) {
        super(pack);
        this.pack = pack;
        this.enabled = enabled;
    }
    
    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
    
    @Override
    public void setEnabled(final boolean enabled) {
        final MinecraftServer server = MinecraftServer.getServer();
        final List<Pack> enabledPacks = new ArrayList<Pack>(server.getPackRepository().getSelectedPacks());
        final Pack packToChange = server.getPackRepository().getPack(this.getName());
        if (packToChange == null) {
            throw new IllegalStateException("Cannot toggle state of pack that doesn't exist: " + this.getName());
        }
        if (enabled == enabledPacks.contains(packToChange)) {
            return;
        }
        if (enabled) {
            packToChange.getDefaultPosition().insert(enabledPacks, packToChange, Pack::selectionConfig, false);
        }
        else {
            enabledPacks.remove(packToChange);
        }
        server.reloadResources((Collection<String>)enabledPacks.stream().map((Function<? super Object, ?>)Pack::getId).toList(), ServerResourcesReloadedEvent.Cause.PLUGIN);
    }
    
    @Override
    public Component computeDisplayName() {
        return PaperAdventure.asAdventure(this.pack.getChatLink(this.enabled));
    }
}

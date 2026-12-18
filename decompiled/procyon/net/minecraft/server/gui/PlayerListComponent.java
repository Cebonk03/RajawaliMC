// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.gui;

import net.minecraft.server.level.ServerPlayer;
import java.util.Vector;
import net.minecraft.server.MinecraftServer;
import javax.swing.JList;

public class PlayerListComponent extends JList<String>
{
    private final MinecraftServer server;
    private int tickCount;
    
    public PlayerListComponent(final MinecraftServer server) {
        (this.server = server).addTickable(this::tick);
    }
    
    public void tick() {
        if (this.tickCount++ % 20 == 0) {
            final Vector<String> list = new Vector<String>();
            for (int i = 0; i < this.server.getPlayerList().getPlayers().size(); ++i) {
                list.add(this.server.getPlayerList().getPlayers().get(i).getGameProfile().name());
            }
            this.setListData(list);
        }
    }
}

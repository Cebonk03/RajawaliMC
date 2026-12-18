// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import io.papermc.paper.datapack.Datapack;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Locale;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import java.util.Collection;
import java.util.Objects;
import org.bukkit.GameRule;
import org.bukkit.Chunk;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import org.bukkit.World;
import org.bukkit.Server;
import me.lucko.spark.paper.common.platform.world.WorldInfoProvider;

public class PaperWorldInfoProvider implements WorldInfoProvider
{
    private final Server server;
    
    public PaperWorldInfoProvider(final Server server) {
        this.server = server;
    }
    
    @Override
    public CountsResult pollCounts() {
        final int players = this.server.getOnlinePlayers().size();
        int entities = 0;
        int tileEntities = 0;
        int chunks = 0;
        for (final World world : this.server.getWorlds()) {
            entities += world.getEntityCount();
            tileEntities += world.getTileEntityCount();
            chunks += world.getChunkCount();
        }
        return new CountsResult(players, entities, tileEntities, chunks);
    }
    
    @Override
    public WorldInfoProvider.ChunksResult<PaperWorldInfoProvider.PaperChunkInfo> pollChunks() {
        final WorldInfoProvider.ChunksResult<PaperWorldInfoProvider.PaperChunkInfo> data = (WorldInfoProvider.ChunksResult<PaperWorldInfoProvider.PaperChunkInfo>)new WorldInfoProvider.ChunksResult();
        for (final World world : this.server.getWorlds()) {
            final Chunk[] chunks = world.getLoadedChunks();
            final List<PaperWorldInfoProvider.PaperChunkInfo> list = new ArrayList<PaperWorldInfoProvider.PaperChunkInfo>(chunks.length);
            for (final Chunk chunk : chunks) {
                if (chunk != null) {
                    list.add(new PaperWorldInfoProvider.PaperChunkInfo(chunk));
                }
            }
            data.put(world.getName(), (List)list);
        }
        return data;
    }
    
    @Override
    public WorldInfoProvider.GameRulesResult pollGameRules() {
        final WorldInfoProvider.GameRulesResult data = new WorldInfoProvider.GameRulesResult();
        boolean addDefaults = true;
        for (final World world : this.server.getWorlds()) {
            for (final String gameRule : world.getGameRules()) {
                final GameRule<?> ruleObj = GameRule.getByName(gameRule);
                if (ruleObj != null) {
                    if (addDefaults) {
                        final Object defaultValue = world.getGameRuleDefault(ruleObj);
                        data.putDefault(gameRule, Objects.toString(defaultValue));
                    }
                    final Object value = world.getGameRuleValue(ruleObj);
                    data.put(gameRule, world.getName(), Objects.toString(value));
                }
            }
            addDefaults = false;
        }
        return data;
    }
    
    @Override
    public Collection<WorldInfoProvider.DataPackInfo> pollDataPacks() {
        this.server.getDatapackManager().refreshPacks();
        return this.server.getDatapackManager().getPacks().stream().map(pack -> new WorldInfoProvider.DataPackInfo(PlainTextComponentSerializer.plainText().serialize(pack.getTitle()), PlainTextComponentSerializer.plainText().serialize(pack.getDescription()), pack.getSource().toString().toLowerCase(Locale.ROOT).replace("_", ""))).collect((Collector<? super Object, ?, Collection<WorldInfoProvider.DataPackInfo>>)Collectors.toList());
    }
}

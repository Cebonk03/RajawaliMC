// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.List;
import net.minecraft.util.datafix.DataFixTypes;
import java.util.function.Function;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.SavedData;

public class ScoreboardSaveData extends SavedData
{
    public static final SavedDataType<ScoreboardSaveData> TYPE;
    private Packed data;
    
    private ScoreboardSaveData() {
        this(Packed.EMPTY);
    }
    
    public ScoreboardSaveData(final Packed data) {
        this.data = data;
    }
    
    public Packed getData() {
        return this.data;
    }
    
    public void setData(final Packed data) {
        if (!data.equals(this.data)) {
            this.data = data;
            this.setDirty();
        }
    }
    
    static {
        TYPE = new SavedDataType<ScoreboardSaveData>("scoreboard", ScoreboardSaveData::new, Packed.CODEC.xmap((Function<? super Packed, ? extends ScoreboardSaveData>)ScoreboardSaveData::new, (Function<? super ScoreboardSaveData, ? extends Packed>)ScoreboardSaveData::getData), DataFixTypes.SAVED_DATA_SCOREBOARD);
    }
    
    record Packed(List<Objective.Packed> objectives, List<Scoreboard.PackedScore> scores, Map<DisplaySlot, String> displaySlots, List<PlayerTeam.Packed> teams) {
        public static final Packed EMPTY;
        public static final Codec<Packed> CODEC;
        
        static {
            EMPTY = new Packed(List.of(), List.of(), Map.of(), List.of());
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Objective.Packed.CODEC.listOf().optionalFieldOf("Objectives", List.of()).forGetter(Packed::objectives), Scoreboard.PackedScore.CODEC.listOf().optionalFieldOf("PlayerScores", List.of()).forGetter(Packed::scores), Codec.unboundedMap(DisplaySlot.CODEC, Codec.STRING).optionalFieldOf("DisplaySlots", Map.of()).forGetter(Packed::displaySlots), PlayerTeam.Packed.CODEC.listOf().optionalFieldOf("Teams", List.of()).forGetter(Packed::teams)).apply(instance, Packed::new));
        }
    }
}

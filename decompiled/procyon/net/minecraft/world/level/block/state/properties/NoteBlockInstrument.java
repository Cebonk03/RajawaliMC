// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.util.StringRepresentable;

public enum NoteBlockInstrument implements StringRepresentable
{
    HARP("harp", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_HARP, Type.BASE_BLOCK), 
    BASEDRUM("basedrum", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_BASEDRUM, Type.BASE_BLOCK), 
    SNARE("snare", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_SNARE, Type.BASE_BLOCK), 
    HAT("hat", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_HAT, Type.BASE_BLOCK), 
    BASS("bass", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_BASS, Type.BASE_BLOCK), 
    FLUTE("flute", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_FLUTE, Type.BASE_BLOCK), 
    BELL("bell", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_BELL, Type.BASE_BLOCK), 
    GUITAR("guitar", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_GUITAR, Type.BASE_BLOCK), 
    CHIME("chime", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_CHIME, Type.BASE_BLOCK), 
    XYLOPHONE("xylophone", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_XYLOPHONE, Type.BASE_BLOCK), 
    IRON_XYLOPHONE("iron_xylophone", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE, Type.BASE_BLOCK), 
    COW_BELL("cow_bell", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_COW_BELL, Type.BASE_BLOCK), 
    DIDGERIDOO("didgeridoo", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_DIDGERIDOO, Type.BASE_BLOCK), 
    BIT("bit", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_BIT, Type.BASE_BLOCK), 
    BANJO("banjo", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_BANJO, Type.BASE_BLOCK), 
    PLING("pling", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_PLING, Type.BASE_BLOCK), 
    ZOMBIE("zombie", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_ZOMBIE, Type.MOB_HEAD), 
    SKELETON("skeleton", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_SKELETON, Type.MOB_HEAD), 
    CREEPER("creeper", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_CREEPER, Type.MOB_HEAD), 
    DRAGON("dragon", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_ENDER_DRAGON, Type.MOB_HEAD), 
    WITHER_SKELETON("wither_skeleton", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_WITHER_SKELETON, Type.MOB_HEAD), 
    PIGLIN("piglin", (Holder<SoundEvent>)SoundEvents.NOTE_BLOCK_IMITATE_PIGLIN, Type.MOB_HEAD), 
    CUSTOM_HEAD("custom_head", (Holder<SoundEvent>)SoundEvents.UI_BUTTON_CLICK, Type.CUSTOM);
    
    private final String name;
    private final Holder<SoundEvent> soundEvent;
    private final Type type;
    
    private NoteBlockInstrument(final String name, final Holder<SoundEvent> soundEvent, final Type type) {
        this.name = name;
        this.soundEvent = soundEvent;
        this.type = type;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public Holder<SoundEvent> getSoundEvent() {
        return this.soundEvent;
    }
    
    public boolean isTunable() {
        return this.type == Type.BASE_BLOCK;
    }
    
    public boolean hasCustomSound() {
        return this.type == Type.CUSTOM;
    }
    
    public boolean worksAboveNoteBlock() {
        return this.type != Type.BASE_BLOCK;
    }
    
    enum Type
    {
        BASE_BLOCK, 
        MOB_HEAD, 
        CUSTOM;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;

public class Note
{
    private static final float[] pitchArray;
    private final byte note;
    
    public Note(final int note) {
        Preconditions.checkArgument(note >= 0 && note <= 24, (Object)"The note value has to be between 0 and 24.");
        this.note = (byte)note;
    }
    
    public Note(final int octave, @NotNull Tone tone, boolean sharped) {
        if (sharped && !tone.isSharpable()) {
            tone = Tone.values()[tone.ordinal() + 1];
            sharped = false;
        }
        if (octave < 0 || octave > 2 || (octave == 2 && (tone != Tone.F || !sharped))) {
            throw new IllegalArgumentException("Tone and octave have to be between F#0 and F#2");
        }
        this.note = (byte)(octave * 12 + tone.getId(sharped));
    }
    
    @NotNull
    public static Note flat(final int octave, @NotNull Tone tone) {
        Preconditions.checkArgument(octave != 2, (Object)"Octave cannot be 2 for flats");
        tone = ((tone == Tone.G) ? Tone.F : Tone.values()[tone.ordinal() - 1]);
        return new Note(octave, tone, tone.isSharpable());
    }
    
    @NotNull
    public static Note sharp(final int octave, @NotNull final Tone tone) {
        return new Note(octave, tone, true);
    }
    
    @NotNull
    public static Note natural(final int octave, @NotNull final Tone tone) {
        Preconditions.checkArgument(octave != 2, (Object)"Octave cannot be 2 for naturals");
        return new Note(octave, tone, false);
    }
    
    @NotNull
    public Note sharped() {
        Preconditions.checkArgument(this.note < 24, (Object)"This note cannot be sharped because it is the highest known note!");
        return new Note(this.note + 1);
    }
    
    @NotNull
    public Note flattened() {
        Preconditions.checkArgument(this.note > 0, (Object)"This note cannot be flattened because it is the lowest known note!");
        return new Note(this.note - 1);
    }
    
    @ApiStatus.Internal
    public byte getId() {
        return this.note;
    }
    
    public int getOctave() {
        return this.note / 12;
    }
    
    private byte getToneByte() {
        return (byte)(this.note % 12);
    }
    
    @NotNull
    public Tone getTone() {
        return Tone.getById(this.getToneByte());
    }
    
    public boolean isSharped() {
        final byte note = this.getToneByte();
        return Tone.getById(note).isSharped(note);
    }
    
    public float getPitch() {
        return Note.pitchArray[this.note];
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = 31 * result + this.note;
        return result;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final Note other = (Note)obj;
        return this.note == other.note;
    }
    
    @Override
    public String toString() {
        return "Note{" + this.getTone().toString() + (this.isSharped() ? "#" : "");
    }
    
    static {
        pitchArray = new float[25];
        for (int i = 0; i <= 24; ++i) {
            Note.pitchArray[i] = (float)Math.pow(2.0, (i - 12) / 12.0f);
        }
    }
    
    public enum Tone
    {
        G(1, true), 
        A(3, true), 
        B(5, false), 
        C(6, true), 
        D(8, true), 
        E(10, false), 
        F(11, true);
        
        private final boolean sharpable;
        private final byte id;
        private static final Map<Byte, Tone> BY_DATA;
        public static final byte TONES_COUNT = 12;
        
        private Tone(final int id, final boolean sharpable) {
            this.id = (byte)(id % 12);
            this.sharpable = sharpable;
        }
        
        @ApiStatus.Internal
        public byte getId() {
            return this.getId(false);
        }
        
        @ApiStatus.Internal
        public byte getId(final boolean sharped) {
            final byte id = (byte)((sharped && this.sharpable) ? (this.id + 1) : this.id);
            return (byte)(id % 12);
        }
        
        public boolean isSharpable() {
            return this.sharpable;
        }
        
        @ApiStatus.Internal
        public boolean isSharped(final byte id) {
            if (id == this.getId(false)) {
                return false;
            }
            if (id == this.getId(true)) {
                return true;
            }
            throw new IllegalArgumentException("The id isn't matching to the tone.");
        }
        
        @ApiStatus.Internal
        @Nullable
        public static Tone getById(final byte id) {
            return Tone.BY_DATA.get(id);
        }
        
        static {
            BY_DATA = Maps.newHashMap();
            for (final Tone tone : values()) {
                int id = tone.id % 12;
                Tone.BY_DATA.put((byte)id, tone);
                if (tone.isSharpable()) {
                    id = (id + 1) % 12;
                    Tone.BY_DATA.put((byte)id, tone);
                }
            }
        }
    }
}

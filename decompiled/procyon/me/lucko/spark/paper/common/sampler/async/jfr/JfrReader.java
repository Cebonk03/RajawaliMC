// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async.jfr;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.nio.ByteOrder;
import java.io.IOException;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.util.HashMap;
import java.nio.file.Path;
import java.lang.reflect.Constructor;
import me.lucko.spark.paper.common.sampler.async.AsyncStackTraceElement;
import java.util.Map;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.io.Closeable;

public class JfrReader implements Closeable
{
    private static final int BUFFER_SIZE = 2097152;
    private static final int CHUNK_HEADER_SIZE = 68;
    private static final int CHUNK_SIGNATURE = 1179406848;
    private static final byte STATE_NEW_CHUNK = 0;
    private static final byte STATE_READING = 1;
    private static final byte STATE_EOF = 2;
    private static final byte STATE_INCOMPLETE = 3;
    private final FileChannel ch;
    private ByteBuffer buf;
    private final long fileSize;
    private long filePosition;
    private byte state;
    public long startNanos;
    public long endNanos;
    public long startTicks;
    public long chunkStartNanos;
    public long chunkEndNanos;
    public long chunkStartTicks;
    public long ticksPerSec;
    public boolean stopAtNewChunk;
    public final Dictionary<JfrClass> types;
    public final Map<String, JfrClass> typesByName;
    public final Dictionary<String> threads;
    public final Dictionary<ClassRef> classes;
    public final Dictionary<String> strings;
    public final Dictionary<byte[]> symbols;
    public final Dictionary<MethodRef> methods;
    public final Dictionary<StackTrace> stackTraces;
    public final Dictionary<AsyncStackTraceElement> stackFrames;
    public final Map<String, String> settings;
    public final Map<String, Map<Integer, String>> enums;
    private final Dictionary<Constructor<? extends Event>> customEvents;
    private int executionSample;
    private int nativeMethodSample;
    private int wallClockSample;
    private int allocationInNewTLAB;
    private int allocationOutsideTLAB;
    private int allocationSample;
    private int liveObject;
    private int monitorEnter;
    private int threadPark;
    private int activeSetting;
    private int malloc;
    private int free;
    
    public JfrReader(final Path path) throws IOException {
        this.startNanos = Long.MAX_VALUE;
        this.endNanos = Long.MIN_VALUE;
        this.startTicks = Long.MAX_VALUE;
        this.types = new Dictionary<JfrClass>();
        this.typesByName = new HashMap<String, JfrClass>();
        this.threads = new Dictionary<String>();
        this.classes = new Dictionary<ClassRef>();
        this.strings = new Dictionary<String>();
        this.symbols = new Dictionary<byte[]>();
        this.methods = new Dictionary<MethodRef>();
        this.stackTraces = new Dictionary<StackTrace>();
        this.stackFrames = new Dictionary<AsyncStackTraceElement>();
        this.settings = new HashMap<String, String>();
        this.enums = new HashMap<String, Map<Integer, String>>();
        this.customEvents = new Dictionary<Constructor<? extends Event>>();
        this.ch = FileChannel.open(path, StandardOpenOption.READ);
        this.buf = ByteBuffer.allocateDirect(2097152);
        this.fileSize = this.ch.size();
        this.buf.flip();
        this.ensureBytes(68);
        if (!this.readChunk(0)) {
            throw new IOException("Incomplete JFR file");
        }
    }
    
    public JfrReader(final ByteBuffer buf) throws IOException {
        this.startNanos = Long.MAX_VALUE;
        this.endNanos = Long.MIN_VALUE;
        this.startTicks = Long.MAX_VALUE;
        this.types = new Dictionary<JfrClass>();
        this.typesByName = new HashMap<String, JfrClass>();
        this.threads = new Dictionary<String>();
        this.classes = new Dictionary<ClassRef>();
        this.strings = new Dictionary<String>();
        this.symbols = new Dictionary<byte[]>();
        this.methods = new Dictionary<MethodRef>();
        this.stackTraces = new Dictionary<StackTrace>();
        this.stackFrames = new Dictionary<AsyncStackTraceElement>();
        this.settings = new HashMap<String, String>();
        this.enums = new HashMap<String, Map<Integer, String>>();
        this.customEvents = new Dictionary<Constructor<? extends Event>>();
        this.ch = null;
        this.buf = buf;
        this.fileSize = buf.limit();
        buf.order(ByteOrder.BIG_ENDIAN);
        if (!this.readChunk(0)) {
            throw new IOException("Incomplete JFR file");
        }
    }
    
    @Override
    public void close() throws IOException {
        if (this.ch != null) {
            this.ch.close();
        }
    }
    
    public boolean eof() {
        return this.state >= 2;
    }
    
    public boolean incomplete() {
        return this.state == 3;
    }
    
    public long durationNanos() {
        return this.endNanos - this.startNanos;
    }
    
    public long chunkDurationNanos() {
        return this.chunkEndNanos - this.chunkStartNanos;
    }
    
    public <E extends Event> void registerEvent(final String name, final Class<E> eventClass) {
        final JfrClass type = this.typesByName.get(name);
        if (type != null) {
            try {
                this.customEvents.put(type.id, eventClass.getConstructor(JfrReader.class));
            }
            catch (final NoSuchMethodException e) {
                throw new IllegalArgumentException("No suitable constructor found");
            }
        }
    }
    
    public boolean hasMoreChunks() throws IOException {
        return (this.state == 0) ? this.readChunk(this.buf.position()) : (this.state == 1);
    }
    
    public List<Event> readAllEvents() throws IOException {
        return this.readAllEvents((Class<Event>)null);
    }
    
    public <E extends Event> List<E> readAllEvents(final Class<E> cls) throws IOException {
        final ArrayList<E> events = new ArrayList<E>();
        E event;
        while ((event = this.readEvent(cls)) != null) {
            events.add(event);
        }
        Collections.sort(events);
        return events;
    }
    
    public Event readEvent() throws IOException {
        return this.readEvent((Class<Event>)null);
    }
    
    public <E extends Event> E readEvent(final Class<E> cls) throws IOException {
        while (this.ensureBytes(68)) {
            final int pos = this.buf.position();
            final int size = this.getVarint();
            final int type = this.getVarint();
            if (type == 76 && this.buf.getInt(pos) == 1179406848) {
                if (this.state != 0 && this.stopAtNewChunk) {
                    this.buf.position();
                    this.state = 0;
                }
                else if (this.readChunk(pos)) {
                    continue;
                }
                return null;
            }
            Label_0449: {
                if (type == this.executionSample || type == this.nativeMethodSample) {
                    if (cls == null || cls == ExecutionSample.class) {
                        return (E)this.readExecutionSample(false);
                    }
                }
                else if (type == this.wallClockSample) {
                    if (cls == null || cls == ExecutionSample.class) {
                        return (E)this.readExecutionSample(true);
                    }
                }
                else if (type == this.allocationInNewTLAB) {
                    if (cls == null || cls == AllocationSample.class) {
                        return (E)this.readAllocationSample(true);
                    }
                }
                else if (type == this.allocationOutsideTLAB || type == this.allocationSample) {
                    if (cls == null || cls == AllocationSample.class) {
                        return (E)this.readAllocationSample(false);
                    }
                }
                else if (type == this.malloc) {
                    if (cls == null || cls == MallocEvent.class) {
                        return (E)this.readMallocEvent(true);
                    }
                }
                else if (type == this.free) {
                    if (cls == null || cls == MallocEvent.class) {
                        return (E)this.readMallocEvent(false);
                    }
                }
                else if (type == this.liveObject) {
                    if (cls == null || cls == LiveObject.class) {
                        return (E)this.readLiveObject();
                    }
                }
                else if (type == this.monitorEnter) {
                    if (cls == null || cls == ContendedLock.class) {
                        return (E)this.readContendedLock(false);
                    }
                }
                else if (type == this.threadPark) {
                    if (cls == null || cls == ContendedLock.class) {
                        return (E)this.readContendedLock(true);
                    }
                }
                else if (type == this.activeSetting) {
                    this.readActiveSetting();
                }
                else {
                    final Constructor<? extends Event> customEvent = this.customEvents.get(type);
                    if (customEvent != null) {
                        if (cls != null) {
                            if (cls != customEvent.getDeclaringClass()) {
                                break Label_0449;
                            }
                        }
                        try {
                            return (E)customEvent.newInstance(this);
                        }
                        catch (final ReflectiveOperationException e) {
                            throw new IllegalStateException(e);
                        }
                        finally {
                            this.seek(this.filePosition + pos + size);
                        }
                    }
                }
            }
            this.seek(this.filePosition + pos + size);
        }
        this.state = 2;
        return null;
    }
    
    private ExecutionSample readExecutionSample(final boolean hasSamples) {
        final long time = this.getVarlong();
        final int tid = this.getVarint();
        final int stackTraceId = this.getVarint();
        final int threadState = this.getVarint();
        final int samples = hasSamples ? this.getVarint() : 1;
        return new ExecutionSample(time, tid, stackTraceId, threadState, samples);
    }
    
    private AllocationSample readAllocationSample(final boolean tlab) {
        final long time = this.getVarlong();
        final int tid = this.getVarint();
        final int stackTraceId = this.getVarint();
        final int classId = this.getVarint();
        final long allocationSize = this.getVarlong();
        final long tlabSize = tlab ? this.getVarlong() : 0L;
        return new AllocationSample(time, tid, stackTraceId, classId, allocationSize, tlabSize);
    }
    
    private MallocEvent readMallocEvent(final boolean hasSize) {
        final long time = this.getVarlong();
        final int tid = this.getVarint();
        final int stackTraceId = this.getVarint();
        final long address = this.getVarlong();
        final long size = hasSize ? this.getVarlong() : 0L;
        return new MallocEvent(time, tid, stackTraceId, address, size);
    }
    
    private LiveObject readLiveObject() {
        final long time = this.getVarlong();
        final int tid = this.getVarint();
        final int stackTraceId = this.getVarint();
        final int classId = this.getVarint();
        final long allocationSize = this.getVarlong();
        final long allocatimeTime = this.getVarlong();
        return new LiveObject(time, tid, stackTraceId, classId, allocationSize, allocatimeTime);
    }
    
    private ContendedLock readContendedLock(final boolean hasTimeout) {
        final long time = this.getVarlong();
        final long duration = this.getVarlong();
        final int tid = this.getVarint();
        final int stackTraceId = this.getVarint();
        final int classId = this.getVarint();
        if (hasTimeout) {
            this.getVarlong();
        }
        final long until = this.getVarlong();
        final long address = this.getVarlong();
        return new ContendedLock(time, tid, stackTraceId, duration, classId);
    }
    
    private void readActiveSetting() {
        for (final JfrField field : this.typesByName.get("jdk.ActiveSetting").fields) {
            this.getVarlong();
            if ("id".equals(field.name)) {
                break;
            }
        }
        final String name = this.getString();
        final String value = this.getString();
        this.settings.put(name, value);
    }
    
    private boolean readChunk(final int pos) throws IOException {
        if (pos + 68 > this.buf.limit() || this.buf.getInt(pos) != 1179406848) {
            throw new IOException("Not a valid JFR file");
        }
        final int version = this.buf.getInt(pos + 4);
        if (version < 131072 || version > 196607) {
            throw new IOException("Unsupported JFR version: " + (version >>> 16) + "." + (version & 0xFFFF));
        }
        final long chunkStart = this.filePosition + pos;
        final long chunkSize = this.buf.getLong(pos + 8);
        if (chunkStart + chunkSize > this.fileSize) {
            this.state = 3;
            return false;
        }
        final long cpOffset = this.buf.getLong(pos + 16);
        final long metaOffset = this.buf.getLong(pos + 24);
        if (cpOffset == 0L || metaOffset == 0L) {
            this.state = 3;
            return false;
        }
        this.chunkStartNanos = this.buf.getLong(pos + 32);
        this.chunkEndNanos = this.buf.getLong(pos + 32) + this.buf.getLong(pos + 40);
        this.chunkStartTicks = this.buf.getLong(pos + 48);
        this.ticksPerSec = this.buf.getLong(pos + 56);
        this.startNanos = Math.min(this.startNanos, this.chunkStartNanos);
        this.endNanos = Math.max(this.endNanos, this.chunkEndNanos);
        this.startTicks = Math.min(this.startTicks, this.chunkStartTicks);
        this.types.clear();
        this.typesByName.clear();
        this.readMeta(chunkStart + metaOffset);
        this.readConstantPool(chunkStart + cpOffset);
        this.cacheEventTypes();
        this.seek(chunkStart + 68L);
        this.state = 1;
        return true;
    }
    
    private void readMeta(final long metaOffset) throws IOException {
        this.seek(metaOffset);
        this.ensureBytes(5);
        final int posBeforeSize = this.buf.position();
        this.ensureBytes(this.getVarint() - (this.buf.position() - posBeforeSize));
        this.getVarint();
        this.getVarlong();
        this.getVarlong();
        this.getVarlong();
        final String[] strings = new String[this.getVarint()];
        for (int i = 0; i < strings.length; ++i) {
            strings[i] = this.getString();
        }
        this.readElement(strings);
    }
    
    private Element readElement(final String[] strings) {
        final String name = strings[this.getVarint()];
        final int attributeCount = this.getVarint();
        final Map<String, String> attributes = new HashMap<String, String>(attributeCount);
        for (int i = 0; i < attributeCount; ++i) {
            attributes.put(strings[this.getVarint()], strings[this.getVarint()]);
        }
        final Element e = this.createElement(name, attributes);
        for (int childCount = this.getVarint(), j = 0; j < childCount; ++j) {
            e.addChild(this.readElement(strings));
        }
        return e;
    }
    
    private Element createElement(final String name, final Map<String, String> attributes) {
        switch (name) {
            case "class": {
                final JfrClass type = new JfrClass(attributes);
                if (!attributes.containsKey("superType")) {
                    this.types.put(type.id, type);
                }
                this.typesByName.put(type.name, type);
                return type;
            }
            case "field": {
                return new JfrField(attributes);
            }
            default: {
                return new Element();
            }
        }
    }
    
    private void readConstantPool(long cpOffset) throws IOException {
        long delta;
        do {
            this.seek(cpOffset);
            this.ensureBytes(5);
            final int posBeforeSize = this.buf.position();
            this.ensureBytes(this.getVarint() - (this.buf.position() - posBeforeSize));
            this.getVarint();
            this.getVarlong();
            this.getVarlong();
            delta = this.getVarlong();
            this.getVarint();
            for (int poolCount = this.getVarint(), i = 0; i < poolCount; ++i) {
                final int type = this.getVarint();
                this.readConstants(this.types.get(type));
            }
        } while (delta != 0L && (cpOffset += delta) > 0L);
    }
    
    private void readConstants(final JfrClass type) {
        final String name = type.name;
        switch (name) {
            case "jdk.types.ChunkHeader": {
                this.buf.position();
                break;
            }
            case "java.lang.Thread": {
                this.readThreads(type.fields.size());
                break;
            }
            case "java.lang.Class": {
                this.readClasses(type.fields.size());
                break;
            }
            case "java.lang.String": {
                this.readStrings();
                break;
            }
            case "jdk.types.Symbol": {
                this.readSymbols();
                break;
            }
            case "jdk.types.Method": {
                this.readMethods();
                break;
            }
            case "jdk.types.StackTrace": {
                this.readStackTraces();
                break;
            }
            default: {
                if (type.simpleType && type.fields.size() == 1) {
                    this.readEnumValues(type.name);
                    break;
                }
                this.readOtherConstants(type.fields);
                break;
            }
        }
    }
    
    private void readThreads(final int fieldCount) {
        for (int count = this.threads.preallocate(this.getVarint()), i = 0; i < count; ++i) {
            final long id = this.getVarlong();
            final String osName = this.getString();
            final int osThreadId = this.getVarint();
            final String javaName = this.getString();
            final long javaThreadId = this.getVarlong();
            this.readFields(fieldCount - 4);
            this.threads.put(id, (javaName != null) ? javaName : osName);
        }
    }
    
    private void readClasses(final int fieldCount) {
        for (int count = this.classes.preallocate(this.getVarint()), i = 0; i < count; ++i) {
            final long id = this.getVarlong();
            final long loader = this.getVarlong();
            final long name = this.getVarlong();
            final long pkg = this.getVarlong();
            final int modifiers = this.getVarint();
            this.readFields(fieldCount - 4);
            this.classes.put(id, new ClassRef(name));
        }
    }
    
    private void readMethods() {
        final int count = this.methods.preallocate(this.getVarint());
        for (int i = 0; i < count; ++i) {
            final long id = this.getVarlong();
            final long cls = this.getVarlong();
            final long name = this.getVarlong();
            final long sig = this.getVarlong();
            final int modifiers = this.getVarint();
            final int hidden = this.getVarint();
            this.methods.put(id, new MethodRef(cls, name, sig));
        }
        this.stackFrames.preallocate(count);
    }
    
    private void readStackTraces() {
        for (int count = this.stackTraces.preallocate(this.getVarint()), i = 0; i < count; ++i) {
            final long id = this.getVarlong();
            final int truncated = this.getVarint();
            final StackTrace stackTrace = this.readStackTrace();
            this.stackTraces.put(id, stackTrace);
        }
    }
    
    private StackTrace readStackTrace() {
        final int depth = this.getVarint();
        final long[] methods = new long[depth];
        final byte[] types = new byte[depth];
        final int[] locations = new int[depth];
        for (int i = 0; i < depth; ++i) {
            methods[i] = this.getVarlong();
            final int line = this.getVarint();
            final int bci = this.getVarint();
            locations[i] = (line << 16 | (bci & 0xFFFF));
            types[i] = this.buf.get();
        }
        return new StackTrace(methods, types, locations);
    }
    
    private void readStrings() {
        for (int count = this.strings.preallocate(this.getVarint()), i = 0; i < count; ++i) {
            this.strings.put(this.getVarlong(), this.getString());
        }
    }
    
    private void readSymbols() {
        for (int count = this.symbols.preallocate(this.getVarint()), i = 0; i < count; ++i) {
            final long id = this.getVarlong();
            if (this.buf.get() != 3) {
                throw new IllegalArgumentException("Invalid symbol encoding");
            }
            this.symbols.put(id, this.getBytes());
        }
    }
    
    private void readEnumValues(final String typeName) {
        final HashMap<Integer, String> map = new HashMap<Integer, String>();
        for (int count = this.getVarint(), i = 0; i < count; ++i) {
            map.put((int)this.getVarlong(), this.getString());
        }
        this.enums.put(typeName, map);
    }
    
    private void readOtherConstants(final List<JfrField> fields) {
        final int stringType = this.getTypeId("java.lang.String");
        final boolean[] numeric = new boolean[fields.size()];
        for (int i = 0; i < numeric.length; ++i) {
            final JfrField f = fields.get(i);
            numeric[i] = (f.constantPool || f.type != stringType);
        }
        for (int count = this.getVarint(), j = 0; j < count; ++j) {
            this.getVarlong();
            this.readFields(numeric);
        }
    }
    
    private void readFields(final boolean[] numeric) {
        for (final boolean n : numeric) {
            if (n) {
                this.getVarlong();
            }
            else {
                this.getString();
            }
        }
    }
    
    private void readFields(int count) {
        while (count-- > 0) {
            this.getVarlong();
        }
    }
    
    private void cacheEventTypes() {
        this.executionSample = this.getTypeId("jdk.ExecutionSample");
        this.nativeMethodSample = this.getTypeId("jdk.NativeMethodSample");
        this.wallClockSample = this.getTypeId("profiler.WallClockSample");
        this.allocationInNewTLAB = this.getTypeId("jdk.ObjectAllocationInNewTLAB");
        this.allocationOutsideTLAB = this.getTypeId("jdk.ObjectAllocationOutsideTLAB");
        this.allocationSample = this.getTypeId("jdk.ObjectAllocationSample");
        this.liveObject = this.getTypeId("profiler.LiveObject");
        this.monitorEnter = this.getTypeId("jdk.JavaMonitorEnter");
        this.threadPark = this.getTypeId("jdk.ThreadPark");
        this.activeSetting = this.getTypeId("jdk.ActiveSetting");
        this.malloc = this.getTypeId("profiler.Malloc");
        this.free = this.getTypeId("profiler.Free");
        this.registerEvent("jdk.CPULoad", CPULoad.class);
        this.registerEvent("jdk.GCHeapSummary", GCHeapSummary.class);
        this.registerEvent("jdk.ObjectCount", ObjectCount.class);
        this.registerEvent("jdk.ObjectCountAfterGC", ObjectCount.class);
    }
    
    private int getTypeId(final String typeName) {
        final JfrClass type = this.typesByName.get(typeName);
        return (type != null) ? type.id : -1;
    }
    
    public int getEnumKey(final String typeName, final String value) {
        final Map<Integer, String> enumValues = this.enums.get(typeName);
        if (enumValues != null) {
            for (final Map.Entry<Integer, String> entry : enumValues.entrySet()) {
                if (value.equals(entry.getValue())) {
                    return entry.getKey();
                }
            }
        }
        return -1;
    }
    
    public String getEnumValue(final String typeName, final int key) {
        return (String)this.enums.get(typeName).get(key);
    }
    
    public int getVarint() {
        int result = 0;
        int shift = 0;
        while (true) {
            final byte b = this.buf.get();
            result |= (b & 0x7F) << shift;
            if (b >= 0) {
                break;
            }
            shift += 7;
        }
        return result;
    }
    
    public long getVarlong() {
        long result = 0L;
        for (int shift = 0; shift < 56; shift += 7) {
            final byte b = this.buf.get();
            result |= ((long)b & 0x7FL) << shift;
            if (b >= 0) {
                return result;
            }
        }
        return result | ((long)this.buf.get() & 0xFFL) << 56;
    }
    
    public float getFloat() {
        return this.buf.getFloat();
    }
    
    public double getDouble() {
        return this.buf.getDouble();
    }
    
    public String getString() {
        switch (this.buf.get()) {
            case 0: {
                return null;
            }
            case 1: {
                return "";
            }
            case 2: {
                return this.strings.get(this.getVarlong());
            }
            case 3: {
                return new String(this.getBytes(), StandardCharsets.UTF_8);
            }
            case 4: {
                final char[] chars = new char[this.getVarint()];
                for (int i = 0; i < chars.length; ++i) {
                    chars[i] = (char)this.getVarint();
                }
                return new String(chars);
            }
            case 5: {
                return new String(this.getBytes(), StandardCharsets.ISO_8859_1);
            }
            default: {
                throw new IllegalArgumentException("Invalid string encoding");
            }
        }
    }
    
    public byte[] getBytes() {
        final byte[] bytes = new byte[this.getVarint()];
        this.buf.get(bytes);
        return bytes;
    }
    
    private void seek(final long pos) throws IOException {
        final long bufPosition = pos - this.filePosition;
        if (bufPosition >= 0L && bufPosition <= this.buf.limit()) {
            this.buf.position();
        }
        else {
            this.filePosition = pos;
            this.ch.position(pos);
            this.buf.rewind().flip();
        }
    }
    
    private boolean ensureBytes(final int needed) throws IOException {
        if (this.buf.remaining() >= needed) {
            return true;
        }
        if (this.ch == null) {
            return false;
        }
        this.filePosition += this.buf.position();
        if (this.buf.capacity() < needed) {
            final ByteBuffer newBuf = ByteBuffer.allocateDirect(needed);
            newBuf.put(this.buf);
            this.buf = newBuf;
        }
        else {
            this.buf.compact();
        }
        while (this.ch.read(this.buf) > 0 && this.buf.position() < needed) {}
        this.buf.flip();
        return this.buf.limit() > 0;
    }
    
    public static class ClassRef
    {
        public final long name;
        
        public ClassRef(final long name) {
            this.name = name;
        }
    }
    
    static class Element
    {
        void addChild(final Element e) {
        }
    }
    
    static class JfrClass extends Element
    {
        final int id;
        final boolean simpleType;
        final String name;
        final List<JfrField> fields;
        
        JfrClass(final Map<String, String> attributes) {
            this.id = Integer.parseInt(attributes.get("id"));
            this.simpleType = "true".equals(attributes.get("simpleType"));
            this.name = attributes.get("name");
            this.fields = new ArrayList<JfrField>(2);
        }
        
        @Override
        void addChild(final Element e) {
            if (e instanceof JfrField) {
                this.fields.add((JfrField)e);
            }
        }
        
        public JfrField field(final String name) {
            for (final JfrField field : this.fields) {
                if (field.name.equals(name)) {
                    return field;
                }
            }
            return null;
        }
    }
    
    static class JfrField extends Element
    {
        final String name;
        final int type;
        final boolean constantPool;
        
        JfrField(final Map<String, String> attributes) {
            this.name = attributes.get("name");
            this.type = Integer.parseInt(attributes.get("class"));
            this.constantPool = "true".equals(attributes.get("constantPool"));
        }
    }
    
    public static class MethodRef
    {
        public final long cls;
        public final long name;
        public final long sig;
        
        public MethodRef(final long cls, final long name, final long sig) {
            this.cls = cls;
            this.name = name;
            this.sig = sig;
        }
    }
    
    public static class StackTrace
    {
        public final long[] methods;
        public final byte[] types;
        public final int[] locations;
        
        public StackTrace(final long[] methods, final byte[] types, final int[] locations) {
            this.methods = methods;
            this.types = types;
            this.locations = locations;
        }
    }
    
    public static class AllocationSample extends Event
    {
        public final int classId;
        public final long allocationSize;
        public final long tlabSize;
        
        public AllocationSample(final long time, final int tid, final int stackTraceId, final int classId, final long allocationSize, final long tlabSize) {
            super(time, tid, stackTraceId);
            this.classId = classId;
            this.allocationSize = allocationSize;
            this.tlabSize = tlabSize;
        }
        
        @Override
        public int hashCode() {
            return this.classId * 127 + this.stackTraceId + ((this.tlabSize == 0L) ? 17 : 0);
        }
        
        @Override
        public boolean sameGroup(final Event o) {
            if (o instanceof AllocationSample) {
                final AllocationSample a = (AllocationSample)o;
                return this.classId == a.classId && this.tlabSize == 0L == (a.tlabSize == 0L);
            }
            return false;
        }
        
        @Override
        public long classId() {
            return this.classId;
        }
        
        @Override
        public long value() {
            return (this.tlabSize != 0L) ? this.tlabSize : this.allocationSize;
        }
    }
    
    static class CPULoad extends Event
    {
        public final float jvmUser;
        public final float jvmSystem;
        public final float machineTotal;
        
        public CPULoad(final JfrReader jfr) {
            super(jfr.getVarlong(), 0, 0);
            this.jvmUser = jfr.getFloat();
            this.jvmSystem = jfr.getFloat();
            this.machineTotal = jfr.getFloat();
        }
    }
    
    static class ContendedLock extends Event
    {
        public final long duration;
        public final int classId;
        
        public ContendedLock(final long time, final int tid, final int stackTraceId, final long duration, final int classId) {
            super(time, tid, stackTraceId);
            this.duration = duration;
            this.classId = classId;
        }
        
        @Override
        public int hashCode() {
            return this.classId * 127 + this.stackTraceId;
        }
        
        @Override
        public boolean sameGroup(final Event o) {
            if (o instanceof ContendedLock) {
                final ContendedLock c = (ContendedLock)o;
                return this.classId == c.classId;
            }
            return false;
        }
        
        @Override
        public long classId() {
            return this.classId;
        }
        
        @Override
        public long value() {
            return this.duration;
        }
    }
    
    public abstract static class Event implements Comparable<Event>
    {
        public final long time;
        public final int tid;
        public final int stackTraceId;
        
        protected Event(final long time, final int tid, final int stackTraceId) {
            this.time = time;
            this.tid = tid;
            this.stackTraceId = stackTraceId;
        }
        
        @Override
        public int compareTo(final Event o) {
            return Long.compare(this.time, o.time);
        }
        
        @Override
        public int hashCode() {
            return this.stackTraceId;
        }
        
        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder(this.getClass().getSimpleName()).append("{time=").append(this.time).append(",tid=").append(this.tid).append(",stackTraceId=").append(this.stackTraceId);
            for (final Field f : this.getClass().getDeclaredFields()) {
                try {
                    sb.append(',').append(f.getName()).append('=').append(f.get(this));
                }
                catch (final ReflectiveOperationException e) {
                    break;
                }
            }
            return sb.append('}').toString();
        }
        
        public boolean sameGroup(final Event o) {
            return this.getClass() == o.getClass();
        }
        
        public long classId() {
            return 0L;
        }
        
        public long samples() {
            return 1L;
        }
        
        public long value() {
            return 1L;
        }
    }
    
    public static class ExecutionSample extends Event
    {
        public final int threadState;
        public final int samples;
        
        public ExecutionSample(final long time, final int tid, final int stackTraceId, final int threadState, final int samples) {
            super(time, tid, stackTraceId);
            this.threadState = threadState;
            this.samples = samples;
        }
        
        @Override
        public long samples() {
            return this.samples;
        }
        
        @Override
        public long value() {
            return this.samples;
        }
    }
    
    static class GCHeapSummary extends Event
    {
        public final int gcId;
        public final boolean afterGC;
        public final long committed;
        public final long reserved;
        public final long used;
        
        public GCHeapSummary(final JfrReader jfr) {
            super(jfr.getVarlong(), 0, 0);
            this.gcId = jfr.getVarint();
            this.afterGC = (jfr.getVarint() > 0);
            final long start = jfr.getVarlong();
            final long committedEnd = jfr.getVarlong();
            this.committed = jfr.getVarlong();
            final long reservedEnd = jfr.getVarlong();
            this.reserved = jfr.getVarlong();
            this.used = jfr.getVarlong();
        }
    }
    
    static class LiveObject extends Event
    {
        public final int classId;
        public final long allocationSize;
        public final long allocationTime;
        
        public LiveObject(final long time, final int tid, final int stackTraceId, final int classId, final long allocationSize, final long allocationTime) {
            super(time, tid, stackTraceId);
            this.classId = classId;
            this.allocationSize = allocationSize;
            this.allocationTime = allocationTime;
        }
        
        @Override
        public int hashCode() {
            return this.classId * 127 + this.stackTraceId;
        }
        
        @Override
        public boolean sameGroup(final Event o) {
            if (o instanceof LiveObject) {
                final LiveObject a = (LiveObject)o;
                return this.classId == a.classId;
            }
            return false;
        }
        
        @Override
        public long classId() {
            return this.classId;
        }
        
        @Override
        public long value() {
            return this.allocationSize;
        }
    }
    
    static class MallocEvent extends Event
    {
        public final long address;
        public final long size;
        
        public MallocEvent(final long time, final int tid, final int stackTraceId, final long address, final long size) {
            super(time, tid, stackTraceId);
            this.address = address;
            this.size = size;
        }
        
        @Override
        public long value() {
            return this.size;
        }
    }
    
    static class ObjectCount extends Event
    {
        public final int gcId;
        public final int classId;
        public final long count;
        public final long totalSize;
        
        public ObjectCount(final JfrReader jfr) {
            super(jfr.getVarlong(), 0, 0);
            this.gcId = jfr.getVarint();
            this.classId = jfr.getVarint();
            this.count = jfr.getVarlong();
            this.totalSize = jfr.getVarlong();
        }
    }
}

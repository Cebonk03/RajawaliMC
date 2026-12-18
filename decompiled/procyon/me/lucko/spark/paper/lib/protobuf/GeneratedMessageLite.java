// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

import java.util.concurrent.ConcurrentHashMap;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.io.IOException;
import java.util.Map;

public abstract class GeneratedMessageLite<MessageType extends GeneratedMessageLite<MessageType, BuilderType>, BuilderType extends Builder<MessageType, BuilderType>> extends AbstractMessageLite<MessageType, BuilderType>
{
    static final int UNINITIALIZED_SERIALIZED_SIZE = Integer.MAX_VALUE;
    private static final int MUTABLE_FLAG_MASK = Integer.MIN_VALUE;
    private static final int MEMOIZED_SERIALIZED_SIZE_MASK = Integer.MAX_VALUE;
    private int memoizedSerializedSize;
    static final int UNINITIALIZED_HASH_CODE = 0;
    protected UnknownFieldSetLite unknownFields;
    private static Map<Class<?>, GeneratedMessageLite<?, ?>> defaultInstanceMap;
    
    public GeneratedMessageLite() {
        this.memoizedSerializedSize = -1;
        this.unknownFields = UnknownFieldSetLite.getDefaultInstance();
    }
    
    boolean isMutable() {
        return (this.memoizedSerializedSize & Integer.MIN_VALUE) != 0x0;
    }
    
    void markImmutable() {
        this.memoizedSerializedSize &= Integer.MAX_VALUE;
    }
    
    int getMemoizedHashCode() {
        return this.memoizedHashCode;
    }
    
    void setMemoizedHashCode(final int value) {
        this.memoizedHashCode = value;
    }
    
    void clearMemoizedHashCode() {
        this.memoizedHashCode = 0;
    }
    
    boolean hashCodeIsNotMemoized() {
        return 0 == this.getMemoizedHashCode();
    }
    
    @Override
    public final Parser<MessageType> getParserForType() {
        return (Parser)this.dynamicMethod(MethodToInvoke.GET_PARSER, null, null);
    }
    
    @Override
    public final MessageType getDefaultInstanceForType() {
        return (MessageType)this.dynamicMethod(MethodToInvoke.GET_DEFAULT_INSTANCE, null, null);
    }
    
    @Override
    public final BuilderType newBuilderForType() {
        return (BuilderType)this.dynamicMethod(MethodToInvoke.NEW_BUILDER, null, null);
    }
    
    MessageType newMutableInstance() {
        return (MessageType)this.dynamicMethod(MethodToInvoke.NEW_MUTABLE_INSTANCE, null, null);
    }
    
    @Override
    public String toString() {
        return MessageLiteToString.toString((MessageLite)this, super.toString());
    }
    
    @Override
    public int hashCode() {
        if (this.isMutable()) {
            return this.computeHashCode();
        }
        if (this.hashCodeIsNotMemoized()) {
            this.setMemoizedHashCode(this.computeHashCode());
        }
        return this.getMemoizedHashCode();
    }
    
    int computeHashCode() {
        return Protobuf.getInstance().schemaFor(this).hashCode(this);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other != null && this.getClass() == other.getClass() && Protobuf.getInstance().schemaFor(this).equals(this, (GeneratedMessageLite)other));
    }
    
    private void ensureUnknownFieldsInitialized() {
        if (this.unknownFields == UnknownFieldSetLite.getDefaultInstance()) {
            this.unknownFields = UnknownFieldSetLite.newInstance();
        }
    }
    
    protected boolean parseUnknownField(final int tag, final CodedInputStream input) throws IOException {
        if (WireFormat.getTagWireType(tag) == 4) {
            return false;
        }
        this.ensureUnknownFieldsInitialized();
        return this.unknownFields.mergeFieldFrom(tag, input);
    }
    
    protected void mergeVarintField(final int tag, final int value) {
        this.ensureUnknownFieldsInitialized();
        this.unknownFields.mergeVarintField(tag, value);
    }
    
    protected void mergeLengthDelimitedField(final int fieldNumber, final ByteString value) {
        this.ensureUnknownFieldsInitialized();
        this.unknownFields.mergeLengthDelimitedField(fieldNumber, value);
    }
    
    protected void makeImmutable() {
        Protobuf.getInstance().schemaFor(this).makeImmutable(this);
        this.markImmutable();
    }
    
    protected final <MessageType2 extends GeneratedMessageLite<MessageType2, BuilderType2>, BuilderType2 extends Builder<MessageType2, BuilderType2>> BuilderType2 createBuilder() {
        return (BuilderType2)this.dynamicMethod(MethodToInvoke.NEW_BUILDER, null, null);
    }
    
    protected final <MessageType2 extends GeneratedMessageLite<MessageType2, BuilderType2>, BuilderType2 extends Builder<MessageType2, BuilderType2>> BuilderType2 createBuilder(final MessageType2 prototype) {
        return this.createBuilder().mergeFrom(prototype);
    }
    
    @Override
    public final boolean isInitialized() {
        return isInitialized(this, true);
    }
    
    @Override
    public final BuilderType toBuilder() {
        final BuilderType builder = (BuilderType)this.dynamicMethod(MethodToInvoke.NEW_BUILDER, null, null);
        return builder.mergeFrom((MessageType)this);
    }
    
    protected abstract Object dynamicMethod(final MethodToInvoke method, final Object arg0, final Object arg1);
    
    void clearMemoizedSerializedSize() {
        this.setMemoizedSerializedSize(Integer.MAX_VALUE);
    }
    
    @Override
    int getMemoizedSerializedSize() {
        return this.memoizedSerializedSize & Integer.MAX_VALUE;
    }
    
    @Override
    void setMemoizedSerializedSize(final int size) {
        if (size < 0) {
            throw new IllegalStateException("serialized size must be non-negative, was " + size);
        }
        this.memoizedSerializedSize = ((this.memoizedSerializedSize & Integer.MIN_VALUE) | (size & Integer.MAX_VALUE));
    }
    
    @Override
    public void writeTo(final CodedOutputStream output) throws IOException {
        Protobuf.getInstance().schemaFor(this).writeTo(this, (Writer)CodedOutputStreamWriter.forCodedOutput(output));
    }
    
    @Override
    int getSerializedSize(final Schema schema) {
        if (this.isMutable()) {
            final int size = this.computeSerializedSize(schema);
            if (size < 0) {
                throw new IllegalStateException("serialized size must be non-negative, was " + size);
            }
            return size;
        }
        else {
            if (this.getMemoizedSerializedSize() != Integer.MAX_VALUE) {
                return this.getMemoizedSerializedSize();
            }
            final int size = this.computeSerializedSize(schema);
            this.setMemoizedSerializedSize(size);
            return size;
        }
    }
    
    @Override
    public int getSerializedSize() {
        return this.getSerializedSize(null);
    }
    
    private int computeSerializedSize(final Schema<?> nullableSchema) {
        if (nullableSchema == null) {
            return Protobuf.getInstance().schemaFor(this).getSerializedSize(this);
        }
        return nullableSchema.getSerializedSize(this);
    }
    
    Object buildMessageInfo() throws Exception {
        return this.dynamicMethod(MethodToInvoke.BUILD_MESSAGE_INFO, null, null);
    }
    
    static <T extends GeneratedMessageLite<?, ?>> T getDefaultInstance(final Class<T> clazz) {
        T result = (T)GeneratedMessageLite.defaultInstanceMap.get(clazz);
        if (result == null) {
            try {
                Class.forName(clazz.getName(), true, clazz.getClassLoader());
            }
            catch (final ClassNotFoundException e) {
                throw new IllegalStateException("Class initialization cannot fail.", e);
            }
            result = (T)GeneratedMessageLite.defaultInstanceMap.get(clazz);
        }
        if (result == null) {
            result = (T)UnsafeUtil.allocateInstance(clazz).getDefaultInstanceForType();
            if (result == null) {
                throw new IllegalStateException();
            }
            GeneratedMessageLite.defaultInstanceMap.put((Class<?>)clazz, (Object)result);
        }
        return result;
    }
    
    protected static <T extends GeneratedMessageLite<?, ?>> void registerDefaultInstance(final Class<T> clazz, final T defaultInstance) {
        defaultInstance.markImmutable();
        GeneratedMessageLite.defaultInstanceMap.put((Class<?>)clazz, (Object)defaultInstance);
    }
    
    protected static Object newMessageInfo(final MessageLite defaultInstance, final String info, final Object[] objects) {
        return new RawMessageInfo(defaultInstance, info, objects);
    }
    
    protected final void mergeUnknownFields(final UnknownFieldSetLite unknownFields) {
        this.unknownFields = UnknownFieldSetLite.mutableCopyOf(this.unknownFields, unknownFields);
    }
    
    public static <ContainingType extends MessageLite, Type> GeneratedMessageLite.GeneratedExtension<ContainingType, Type> newSingularGeneratedExtension(final ContainingType containingTypeDefaultInstance, final Type defaultValue, final MessageLite messageDefaultInstance, final Internal.EnumLiteMap<?> enumTypeMap, final int number, final WireFormat.FieldType type, final Class singularType) {
        return (GeneratedMessageLite.GeneratedExtension<ContainingType, Type>)new GeneratedMessageLite.GeneratedExtension((MessageLite)containingTypeDefaultInstance, (Object)defaultValue, messageDefaultInstance, new GeneratedMessageLite.ExtensionDescriptor((Internal.EnumLiteMap)enumTypeMap, number, type, false, false), singularType);
    }
    
    public static <ContainingType extends MessageLite, Type> GeneratedMessageLite.GeneratedExtension<ContainingType, Type> newRepeatedGeneratedExtension(final ContainingType containingTypeDefaultInstance, final MessageLite messageDefaultInstance, final Internal.EnumLiteMap<?> enumTypeMap, final int number, final WireFormat.FieldType type, final boolean isPacked, final Class singularType) {
        final Type emptyList = (Type)ProtobufArrayList.emptyList();
        return (GeneratedMessageLite.GeneratedExtension<ContainingType, Type>)new GeneratedMessageLite.GeneratedExtension((MessageLite)containingTypeDefaultInstance, (Object)emptyList, messageDefaultInstance, new GeneratedMessageLite.ExtensionDescriptor((Internal.EnumLiteMap)enumTypeMap, number, type, true, isPacked), singularType);
    }
    
    static Method getMethodOrDie(final Class clazz, final String name, final Class... params) {
        try {
            return clazz.getMethod(name, (Class[])params);
        }
        catch (final NoSuchMethodException e) {
            throw new RuntimeException("Generated message class \"" + clazz.getName() + "\" missing method \"" + name + "\".", e);
        }
    }
    
    static Object invokeOrDie(final Method method, final Object object, final Object... params) {
        try {
            return method.invoke(object, params);
        }
        catch (final IllegalAccessException e) {
            throw new RuntimeException("Couldn't use Java reflection to implement protocol message reflection.", e);
        }
        catch (final InvocationTargetException e2) {
            final Throwable cause = e2.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException)cause;
            }
            if (cause instanceof Error) {
                throw (Error)cause;
            }
            throw new RuntimeException("Unexpected exception thrown by generated accessor method.", cause);
        }
    }
    
    private static <MessageType extends GeneratedMessageLite.ExtendableMessage<MessageType, BuilderType>, BuilderType extends GeneratedMessageLite.ExtendableBuilder<MessageType, BuilderType>, T> GeneratedMessageLite.GeneratedExtension<MessageType, T> checkIsLite(final ExtensionLite<MessageType, T> extension) {
        if (!extension.isLite()) {
            throw new IllegalArgumentException("Expected a lite extension.");
        }
        return (GeneratedMessageLite.GeneratedExtension<MessageType, T>)extension;
    }
    
    private static final <T extends GeneratedMessageLite<T, ?>> boolean isInitialized(final T message, final boolean shouldMemoize) {
        final byte memoizedIsInitialized = (byte)message.dynamicMethod(MethodToInvoke.GET_MEMOIZED_IS_INITIALIZED, null, null);
        if (memoizedIsInitialized == 1) {
            return true;
        }
        if (memoizedIsInitialized == 0) {
            return false;
        }
        final boolean isInitialized = Protobuf.getInstance().schemaFor(message).isInitialized(message);
        if (shouldMemoize) {
            message.dynamicMethod(MethodToInvoke.SET_MEMOIZED_IS_INITIALIZED, isInitialized ? message : null, null);
        }
        return isInitialized;
    }
    
    protected static Internal.IntList emptyIntList() {
        return (Internal.IntList)IntArrayList.emptyList();
    }
    
    protected static Internal.IntList mutableCopy(final Internal.IntList list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    protected static Internal.LongList emptyLongList() {
        return (Internal.LongList)LongArrayList.emptyList();
    }
    
    protected static Internal.LongList mutableCopy(final Internal.LongList list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    protected static Internal.FloatList emptyFloatList() {
        return (Internal.FloatList)FloatArrayList.emptyList();
    }
    
    protected static Internal.FloatList mutableCopy(final Internal.FloatList list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    protected static Internal.DoubleList emptyDoubleList() {
        return (Internal.DoubleList)DoubleArrayList.emptyList();
    }
    
    protected static Internal.DoubleList mutableCopy(final Internal.DoubleList list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    protected static Internal.BooleanList emptyBooleanList() {
        return (Internal.BooleanList)BooleanArrayList.emptyList();
    }
    
    protected static Internal.BooleanList mutableCopy(final Internal.BooleanList list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    protected static <E> Internal.ProtobufList<E> emptyProtobufList() {
        return (Internal.ProtobufList<E>)ProtobufArrayList.emptyList();
    }
    
    protected static <E> Internal.ProtobufList<E> mutableCopy(final Internal.ProtobufList<E> list) {
        final int size = list.size();
        return list.mutableCopyWithCapacity(size * 2);
    }
    
    static <T extends GeneratedMessageLite<T, ?>> T parsePartialFrom(final T instance, final CodedInputStream input, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        final T result = ((GeneratedMessageLite<T, BuilderType>)instance).newMutableInstance();
        try {
            final Schema<T> schema = Protobuf.getInstance().schemaFor(result);
            schema.mergeFrom(result, (Reader)CodedInputStreamReader.forCodedInput(input), extensionRegistry);
            schema.makeImmutable(result);
        }
        catch (final InvalidProtocolBufferException e) {
            if (e.getThrownFromInputStream()) {
                e = new InvalidProtocolBufferException(e);
            }
            throw e.setUnfinishedMessage(result);
        }
        catch (final UninitializedMessageException e2) {
            throw e2.asInvalidProtocolBufferException().setUnfinishedMessage(result);
        }
        catch (final IOException e3) {
            if (e3.getCause() instanceof InvalidProtocolBufferException) {
                throw (InvalidProtocolBufferException)e3.getCause();
            }
            throw new InvalidProtocolBufferException(e3).setUnfinishedMessage(result);
        }
        catch (final RuntimeException e4) {
            if (e4.getCause() instanceof InvalidProtocolBufferException) {
                throw (InvalidProtocolBufferException)e4.getCause();
            }
            throw e4;
        }
        return result;
    }
    
    private static <T extends GeneratedMessageLite<T, ?>> T parsePartialFrom(final T defaultInstance, final byte[] input, final int offset, final int length, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        if (length == 0) {
            return defaultInstance;
        }
        final T result = ((GeneratedMessageLite<T, BuilderType>)defaultInstance).newMutableInstance();
        try {
            final Schema<T> schema = Protobuf.getInstance().schemaFor(result);
            schema.mergeFrom(result, input, offset, offset + length, new ArrayDecoders.Registers(extensionRegistry));
            schema.makeImmutable(result);
        }
        catch (final InvalidProtocolBufferException e) {
            if (e.getThrownFromInputStream()) {
                e = new InvalidProtocolBufferException(e);
            }
            throw e.setUnfinishedMessage(result);
        }
        catch (final UninitializedMessageException e2) {
            throw e2.asInvalidProtocolBufferException().setUnfinishedMessage(result);
        }
        catch (final IOException e3) {
            if (e3.getCause() instanceof InvalidProtocolBufferException) {
                throw (InvalidProtocolBufferException)e3.getCause();
            }
            throw new InvalidProtocolBufferException(e3).setUnfinishedMessage(result);
        }
        catch (final IndexOutOfBoundsException e4) {
            throw InvalidProtocolBufferException.truncatedMessage().setUnfinishedMessage(result);
        }
        return result;
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parsePartialFrom(final T defaultInstance, final CodedInputStream input) throws InvalidProtocolBufferException {
        return parsePartialFrom(defaultInstance, input, ExtensionRegistryLite.getEmptyRegistry());
    }
    
    private static <T extends GeneratedMessageLite<T, ?>> T checkMessageInitialized(final T message) throws InvalidProtocolBufferException {
        if (message != null && !message.isInitialized()) {
            throw message.newUninitializedMessageException().asInvalidProtocolBufferException().setUnfinishedMessage(message);
        }
        return message;
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final ByteBuffer data, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parseFrom((T)defaultInstance, CodedInputStream.newInstance(data), extensionRegistry));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final ByteBuffer data) throws InvalidProtocolBufferException {
        return parseFrom(defaultInstance, data, ExtensionRegistryLite.getEmptyRegistry());
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final ByteString data) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parseFrom((T)defaultInstance, data, ExtensionRegistryLite.getEmptyRegistry()));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final ByteString data, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, data, extensionRegistry));
    }
    
    private static <T extends GeneratedMessageLite<T, ?>> T parsePartialFrom(final T defaultInstance, final ByteString data, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        final CodedInputStream input = data.newCodedInput();
        final T message = parsePartialFrom(defaultInstance, input, extensionRegistry);
        try {
            input.checkLastTagWas(0);
        }
        catch (final InvalidProtocolBufferException e) {
            throw e.setUnfinishedMessage(message);
        }
        return message;
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final byte[] data) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, data, 0, data.length, ExtensionRegistryLite.getEmptyRegistry()));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final byte[] data, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, data, 0, data.length, extensionRegistry));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final InputStream input) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, CodedInputStream.newInstance(input), ExtensionRegistryLite.getEmptyRegistry()));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final InputStream input, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, CodedInputStream.newInstance(input), extensionRegistry));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final CodedInputStream input) throws InvalidProtocolBufferException {
        return parseFrom(defaultInstance, input, ExtensionRegistryLite.getEmptyRegistry());
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseFrom(final T defaultInstance, final CodedInputStream input, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialFrom((T)defaultInstance, input, extensionRegistry));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseDelimitedFrom(final T defaultInstance, final InputStream input) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialDelimitedFrom((T)defaultInstance, input, ExtensionRegistryLite.getEmptyRegistry()));
    }
    
    protected static <T extends GeneratedMessageLite<T, ?>> T parseDelimitedFrom(final T defaultInstance, final InputStream input, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        return checkMessageInitialized((T)parsePartialDelimitedFrom((T)defaultInstance, input, extensionRegistry));
    }
    
    private static <T extends GeneratedMessageLite<T, ?>> T parsePartialDelimitedFrom(final T defaultInstance, final InputStream input, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
        int size;
        try {
            final int firstByte = input.read();
            if (firstByte == -1) {
                return null;
            }
            size = CodedInputStream.readRawVarint32(firstByte, input);
        }
        catch (final InvalidProtocolBufferException e) {
            if (e.getThrownFromInputStream()) {
                e = new InvalidProtocolBufferException(e);
            }
            throw e;
        }
        catch (final IOException e2) {
            throw new InvalidProtocolBufferException(e2);
        }
        final InputStream limitedInput = new AbstractMessageLite.Builder.LimitedInputStream(input, size);
        final CodedInputStream codedInput = CodedInputStream.newInstance(limitedInput);
        final T message = parsePartialFrom(defaultInstance, codedInput, extensionRegistry);
        try {
            codedInput.checkLastTagWas(0);
        }
        catch (final InvalidProtocolBufferException e3) {
            throw e3.setUnfinishedMessage(message);
        }
        return message;
    }
    
    static {
        GeneratedMessageLite.defaultInstanceMap = new ConcurrentHashMap<Class<?>, GeneratedMessageLite<?, ?>>();
    }
    
    public enum MethodToInvoke
    {
        GET_MEMOIZED_IS_INITIALIZED, 
        SET_MEMOIZED_IS_INITIALIZED, 
        BUILD_MESSAGE_INFO, 
        NEW_MUTABLE_INSTANCE, 
        NEW_BUILDER, 
        GET_DEFAULT_INSTANCE, 
        GET_PARSER;
    }
    
    public abstract static class Builder<MessageType extends GeneratedMessageLite<MessageType, BuilderType>, BuilderType extends Builder<MessageType, BuilderType>> extends AbstractMessageLite.Builder<MessageType, BuilderType>
    {
        private final MessageType defaultInstance;
        protected MessageType instance;
        
        protected Builder(final MessageType defaultInstance) {
            this.defaultInstance = defaultInstance;
            if (defaultInstance.isMutable()) {
                throw new IllegalArgumentException("Default instance must be immutable.");
            }
            this.instance = this.newMutableInstance();
        }
        
        private MessageType newMutableInstance() {
            return ((GeneratedMessageLite<MessageType, BuilderType>)this.defaultInstance).newMutableInstance();
        }
        
        protected final void copyOnWrite() {
            if (!this.instance.isMutable()) {
                this.copyOnWriteInternal();
            }
        }
        
        protected void copyOnWriteInternal() {
            final MessageType newInstance = this.newMutableInstance();
            mergeFromInstance(newInstance, this.instance);
            this.instance = newInstance;
        }
        
        @Override
        public final boolean isInitialized() {
            return isInitialized((GeneratedMessageLite<GeneratedMessageLite, Builder>)this.instance, false);
        }
        
        @Override
        public final BuilderType clear() {
            if (this.defaultInstance.isMutable()) {
                throw new IllegalArgumentException("Default instance must be immutable.");
            }
            this.instance = this.newMutableInstance();
            return (BuilderType)this;
        }
        
        @Override
        public BuilderType clone() {
            final BuilderType builder = this.getDefaultInstanceForType().newBuilderForType();
            builder.instance = this.buildPartial();
            return builder;
        }
        
        @Override
        public MessageType buildPartial() {
            if (!this.instance.isMutable()) {
                return this.instance;
            }
            this.instance.makeImmutable();
            return this.instance;
        }
        
        @Override
        public final MessageType build() {
            final MessageType result = this.buildPartial();
            if (!result.isInitialized()) {
                throw AbstractMessageLite.Builder.newUninitializedMessageException(result);
            }
            return result;
        }
        
        @Override
        protected BuilderType internalMergeFrom(final MessageType message) {
            return this.mergeFrom(message);
        }
        
        public BuilderType mergeFrom(final MessageType message) {
            if (this.getDefaultInstanceForType().equals(message)) {
                return (BuilderType)this;
            }
            this.copyOnWrite();
            mergeFromInstance(this.instance, message);
            return (BuilderType)this;
        }
        
        @Override
        public BuilderType mergeFrom(final byte[] input, final int offset, final int length, final ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            this.copyOnWrite();
            try {
                Protobuf.getInstance().schemaFor(this.instance).mergeFrom(this.instance, input, offset, offset + length, new ArrayDecoders.Registers(extensionRegistry));
            }
            catch (final InvalidProtocolBufferException e) {
                throw e;
            }
            catch (final IndexOutOfBoundsException e2) {
                throw InvalidProtocolBufferException.truncatedMessage();
            }
            catch (final IOException e3) {
                throw new RuntimeException("Reading from byte array should not throw IOException.", e3);
            }
            return (BuilderType)this;
        }
        
        @Override
        public BuilderType mergeFrom(final byte[] input, final int offset, final int length) throws InvalidProtocolBufferException {
            return this.mergeFrom(input, offset, length, ExtensionRegistryLite.getEmptyRegistry());
        }
        
        @Override
        public BuilderType mergeFrom(final CodedInputStream input, final ExtensionRegistryLite extensionRegistry) throws IOException {
            this.copyOnWrite();
            try {
                Protobuf.getInstance().schemaFor(this.instance).mergeFrom(this.instance, (Reader)CodedInputStreamReader.forCodedInput(input), extensionRegistry);
            }
            catch (final RuntimeException e) {
                if (e.getCause() instanceof IOException) {
                    throw (IOException)e.getCause();
                }
                throw e;
            }
            return (BuilderType)this;
        }
        
        private static <MessageType> void mergeFromInstance(final MessageType dest, final MessageType src) {
            Protobuf.getInstance().schemaFor(dest).mergeFrom(dest, src);
        }
        
        @Override
        public MessageType getDefaultInstanceForType() {
            return this.defaultInstance;
        }
    }
}

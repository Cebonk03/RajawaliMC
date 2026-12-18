/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import java.io.IOException;
import me.lucko.spark.paper.lib.protobuf.ByteString;
import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.GeneratedMessageLite;
import me.lucko.spark.paper.lib.protobuf.Reader;
import me.lucko.spark.paper.lib.protobuf.UnknownFieldSchema;
import me.lucko.spark.paper.lib.protobuf.UnknownFieldSetLite;
import me.lucko.spark.paper.lib.protobuf.WireFormat;
import me.lucko.spark.paper.lib.protobuf.Writer;

@CheckReturnValue
class UnknownFieldSetLiteSchema
extends UnknownFieldSchema<UnknownFieldSetLite, UnknownFieldSetLite> {
    private static transient /* synthetic */ String LbzQvZgAgk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    UnknownFieldSetLiteSchema() {
    }

    @Override
    boolean shouldDiscardUnknownFields(Reader reader) {
        return false;
    }

    @Override
    UnknownFieldSetLite newBuilder() {
        return UnknownFieldSetLite.newInstance();
    }

    @Override
    void addVarint(UnknownFieldSetLite fields, int number, long value) {
        fields.storeField(WireFormat.makeTag(number, 0), value);
    }

    @Override
    void addFixed32(UnknownFieldSetLite fields, int number, int value) {
        fields.storeField(WireFormat.makeTag(number, 5), value);
    }

    @Override
    void addFixed64(UnknownFieldSetLite fields, int number, long value) {
        fields.storeField(WireFormat.makeTag(number, 1), value);
    }

    @Override
    void addLengthDelimited(UnknownFieldSetLite fields, int number, ByteString value) {
        fields.storeField(WireFormat.makeTag(number, 2), value);
    }

    @Override
    void addGroup(UnknownFieldSetLite fields, int number, UnknownFieldSetLite subFieldSet) {
        fields.storeField(WireFormat.makeTag(number, 3), subFieldSet);
    }

    @Override
    UnknownFieldSetLite toImmutable(UnknownFieldSetLite fields) {
        fields.makeImmutable();
        return fields;
    }

    @Override
    void setToMessage(Object message, UnknownFieldSetLite fields) {
        ((GeneratedMessageLite)message).unknownFields = fields;
    }

    @Override
    UnknownFieldSetLite getFromMessage(Object message) {
        return ((GeneratedMessageLite)message).unknownFields;
    }

    @Override
    UnknownFieldSetLite getBuilderFromMessage(Object message) {
        UnknownFieldSetLite unknownFields = this.getFromMessage(message);
        if (unknownFields == UnknownFieldSetLite.getDefaultInstance()) {
            unknownFields = UnknownFieldSetLite.newInstance();
            this.setToMessage(message, unknownFields);
        }
        return unknownFields;
    }

    @Override
    void setBuilderToMessage(Object message, UnknownFieldSetLite fields) {
        this.setToMessage(message, fields);
    }

    @Override
    void makeImmutable(Object message) {
        this.getFromMessage(message).makeImmutable();
    }

    @Override
    void writeTo(UnknownFieldSetLite fields, Writer writer) throws IOException {
        fields.writeTo(writer);
    }

    @Override
    void writeAsMessageSetTo(UnknownFieldSetLite fields, Writer writer) throws IOException {
        fields.writeAsMessageSetTo(writer);
    }

    @Override
    UnknownFieldSetLite merge(UnknownFieldSetLite target, UnknownFieldSetLite source) {
        if (UnknownFieldSetLite.getDefaultInstance().equals(source)) {
            return target;
        }
        if (UnknownFieldSetLite.getDefaultInstance().equals(target)) {
            return UnknownFieldSetLite.mutableCopyOf(target, source);
        }
        return target.mergeFrom(source);
    }

    @Override
    int getSerializedSize(UnknownFieldSetLite unknowns) {
        return unknowns.getSerializedSize();
    }

    @Override
    int getSerializedSizeAsMessageSet(UnknownFieldSetLite unknowns) {
        return unknowns.getSerializedSizeAsMessageSet();
    }
}


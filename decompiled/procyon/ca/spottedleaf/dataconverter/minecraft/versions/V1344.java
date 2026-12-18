// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class V1344
{
    private static final int VERSION = 1344;
    private static final Int2ObjectOpenHashMap<String> BUTTON_ID_TO_NAME;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(1344) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                for (String key : data.keys()) {
                    if (!key.startsWith("key_")) {
                        continue;
                    }
                    final String value = data.getString(key);
                    int code;
                    try {
                        code = Integer.parseInt(value);
                    }
                    catch (final NumberFormatException ex) {
                        continue;
                    }
                    String newEntry = null;
                    if (code < 0) {
                        final int mouseCode = code + 100;
                        switch (mouseCode) {
                            case 0: {
                                newEntry = "key.mouse.left";
                                break;
                            }
                            case 1: {
                                newEntry = "key.mouse.right";
                                break;
                            }
                            case 2: {
                                newEntry = "key.mouse.middle";
                                break;
                            }
                            default: {
                                newEntry = "key.mouse." + (mouseCode + 1);
                                break;
                            }
                        }
                    }
                    else {
                        newEntry = V1344.BUTTON_ID_TO_NAME.getOrDefault(code, "key.unknown");
                    }
                    data.setString(key, newEntry);
                }
                return null;
            }
        });
    }
    
    private V1344() {
    }
    
    static {
        (BUTTON_ID_TO_NAME = new Int2ObjectOpenHashMap<String>()).put(0, "key.unknown");
        V1344.BUTTON_ID_TO_NAME.put(11, "key.0");
        V1344.BUTTON_ID_TO_NAME.put(2, "key.1");
        V1344.BUTTON_ID_TO_NAME.put(3, "key.2");
        V1344.BUTTON_ID_TO_NAME.put(4, "key.3");
        V1344.BUTTON_ID_TO_NAME.put(5, "key.4");
        V1344.BUTTON_ID_TO_NAME.put(6, "key.5");
        V1344.BUTTON_ID_TO_NAME.put(7, "key.6");
        V1344.BUTTON_ID_TO_NAME.put(8, "key.7");
        V1344.BUTTON_ID_TO_NAME.put(9, "key.8");
        V1344.BUTTON_ID_TO_NAME.put(10, "key.9");
        V1344.BUTTON_ID_TO_NAME.put(30, "key.a");
        V1344.BUTTON_ID_TO_NAME.put(40, "key.apostrophe");
        V1344.BUTTON_ID_TO_NAME.put(48, "key.b");
        V1344.BUTTON_ID_TO_NAME.put(43, "key.backslash");
        V1344.BUTTON_ID_TO_NAME.put(14, "key.backspace");
        V1344.BUTTON_ID_TO_NAME.put(46, "key.c");
        V1344.BUTTON_ID_TO_NAME.put(58, "key.caps.lock");
        V1344.BUTTON_ID_TO_NAME.put(51, "key.comma");
        V1344.BUTTON_ID_TO_NAME.put(32, "key.d");
        V1344.BUTTON_ID_TO_NAME.put(211, "key.delete");
        V1344.BUTTON_ID_TO_NAME.put(208, "key.down");
        V1344.BUTTON_ID_TO_NAME.put(18, "key.e");
        V1344.BUTTON_ID_TO_NAME.put(207, "key.end");
        V1344.BUTTON_ID_TO_NAME.put(28, "key.enter");
        V1344.BUTTON_ID_TO_NAME.put(13, "key.equal");
        V1344.BUTTON_ID_TO_NAME.put(1, "key.escape");
        V1344.BUTTON_ID_TO_NAME.put(33, "key.f");
        V1344.BUTTON_ID_TO_NAME.put(59, "key.f1");
        V1344.BUTTON_ID_TO_NAME.put(68, "key.f10");
        V1344.BUTTON_ID_TO_NAME.put(87, "key.f11");
        V1344.BUTTON_ID_TO_NAME.put(88, "key.f12");
        V1344.BUTTON_ID_TO_NAME.put(100, "key.f13");
        V1344.BUTTON_ID_TO_NAME.put(101, "key.f14");
        V1344.BUTTON_ID_TO_NAME.put(102, "key.f15");
        V1344.BUTTON_ID_TO_NAME.put(103, "key.f16");
        V1344.BUTTON_ID_TO_NAME.put(104, "key.f17");
        V1344.BUTTON_ID_TO_NAME.put(105, "key.f18");
        V1344.BUTTON_ID_TO_NAME.put(113, "key.f19");
        V1344.BUTTON_ID_TO_NAME.put(60, "key.f2");
        V1344.BUTTON_ID_TO_NAME.put(61, "key.f3");
        V1344.BUTTON_ID_TO_NAME.put(62, "key.f4");
        V1344.BUTTON_ID_TO_NAME.put(63, "key.f5");
        V1344.BUTTON_ID_TO_NAME.put(64, "key.f6");
        V1344.BUTTON_ID_TO_NAME.put(65, "key.f7");
        V1344.BUTTON_ID_TO_NAME.put(66, "key.f8");
        V1344.BUTTON_ID_TO_NAME.put(67, "key.f9");
        V1344.BUTTON_ID_TO_NAME.put(34, "key.g");
        V1344.BUTTON_ID_TO_NAME.put(41, "key.grave.accent");
        V1344.BUTTON_ID_TO_NAME.put(35, "key.h");
        V1344.BUTTON_ID_TO_NAME.put(199, "key.home");
        V1344.BUTTON_ID_TO_NAME.put(23, "key.i");
        V1344.BUTTON_ID_TO_NAME.put(210, "key.insert");
        V1344.BUTTON_ID_TO_NAME.put(36, "key.j");
        V1344.BUTTON_ID_TO_NAME.put(37, "key.k");
        V1344.BUTTON_ID_TO_NAME.put(82, "key.keypad.0");
        V1344.BUTTON_ID_TO_NAME.put(79, "key.keypad.1");
        V1344.BUTTON_ID_TO_NAME.put(80, "key.keypad.2");
        V1344.BUTTON_ID_TO_NAME.put(81, "key.keypad.3");
        V1344.BUTTON_ID_TO_NAME.put(75, "key.keypad.4");
        V1344.BUTTON_ID_TO_NAME.put(76, "key.keypad.5");
        V1344.BUTTON_ID_TO_NAME.put(77, "key.keypad.6");
        V1344.BUTTON_ID_TO_NAME.put(71, "key.keypad.7");
        V1344.BUTTON_ID_TO_NAME.put(72, "key.keypad.8");
        V1344.BUTTON_ID_TO_NAME.put(73, "key.keypad.9");
        V1344.BUTTON_ID_TO_NAME.put(78, "key.keypad.add");
        V1344.BUTTON_ID_TO_NAME.put(83, "key.keypad.decimal");
        V1344.BUTTON_ID_TO_NAME.put(181, "key.keypad.divide");
        V1344.BUTTON_ID_TO_NAME.put(156, "key.keypad.enter");
        V1344.BUTTON_ID_TO_NAME.put(141, "key.keypad.equal");
        V1344.BUTTON_ID_TO_NAME.put(55, "key.keypad.multiply");
        V1344.BUTTON_ID_TO_NAME.put(74, "key.keypad.subtract");
        V1344.BUTTON_ID_TO_NAME.put(38, "key.l");
        V1344.BUTTON_ID_TO_NAME.put(203, "key.left");
        V1344.BUTTON_ID_TO_NAME.put(56, "key.left.alt");
        V1344.BUTTON_ID_TO_NAME.put(26, "key.left.bracket");
        V1344.BUTTON_ID_TO_NAME.put(29, "key.left.control");
        V1344.BUTTON_ID_TO_NAME.put(42, "key.left.shift");
        V1344.BUTTON_ID_TO_NAME.put(219, "key.left.win");
        V1344.BUTTON_ID_TO_NAME.put(50, "key.m");
        V1344.BUTTON_ID_TO_NAME.put(12, "key.minus");
        V1344.BUTTON_ID_TO_NAME.put(49, "key.n");
        V1344.BUTTON_ID_TO_NAME.put(69, "key.num.lock");
        V1344.BUTTON_ID_TO_NAME.put(24, "key.o");
        V1344.BUTTON_ID_TO_NAME.put(25, "key.p");
        V1344.BUTTON_ID_TO_NAME.put(209, "key.page.down");
        V1344.BUTTON_ID_TO_NAME.put(201, "key.page.up");
        V1344.BUTTON_ID_TO_NAME.put(197, "key.pause");
        V1344.BUTTON_ID_TO_NAME.put(52, "key.period");
        V1344.BUTTON_ID_TO_NAME.put(183, "key.print.screen");
        V1344.BUTTON_ID_TO_NAME.put(16, "key.q");
        V1344.BUTTON_ID_TO_NAME.put(19, "key.r");
        V1344.BUTTON_ID_TO_NAME.put(205, "key.right");
        V1344.BUTTON_ID_TO_NAME.put(184, "key.right.alt");
        V1344.BUTTON_ID_TO_NAME.put(27, "key.right.bracket");
        V1344.BUTTON_ID_TO_NAME.put(157, "key.right.control");
        V1344.BUTTON_ID_TO_NAME.put(54, "key.right.shift");
        V1344.BUTTON_ID_TO_NAME.put(220, "key.right.win");
        V1344.BUTTON_ID_TO_NAME.put(31, "key.s");
        V1344.BUTTON_ID_TO_NAME.put(70, "key.scroll.lock");
        V1344.BUTTON_ID_TO_NAME.put(39, "key.semicolon");
        V1344.BUTTON_ID_TO_NAME.put(53, "key.slash");
        V1344.BUTTON_ID_TO_NAME.put(57, "key.space");
        V1344.BUTTON_ID_TO_NAME.put(20, "key.t");
        V1344.BUTTON_ID_TO_NAME.put(15, "key.tab");
        V1344.BUTTON_ID_TO_NAME.put(22, "key.u");
        V1344.BUTTON_ID_TO_NAME.put(200, "key.up");
        V1344.BUTTON_ID_TO_NAME.put(47, "key.v");
        V1344.BUTTON_ID_TO_NAME.put(17, "key.w");
        V1344.BUTTON_ID_TO_NAME.put(45, "key.x");
        V1344.BUTTON_ID_TO_NAME.put(21, "key.y");
        V1344.BUTTON_ID_TO_NAME.put(44, "key.z");
    }
}

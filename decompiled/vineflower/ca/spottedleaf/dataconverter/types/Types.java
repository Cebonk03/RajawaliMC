package ca.spottedleaf.dataconverter.types;

import ca.spottedleaf.dataconverter.types.json.JsonTypeUtil;
import ca.spottedleaf.dataconverter.types.nbt.NBTTypeUtil;

public interface Types {
   NBTTypeUtil NBT = new NBTTypeUtil();
   JsonTypeUtil JSON = new JsonTypeUtil(false);
   JsonTypeUtil JSON_COMPRESSED = new JsonTypeUtil(true);
}

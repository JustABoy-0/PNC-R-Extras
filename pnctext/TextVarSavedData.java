package net.mcreator.usefulmod.pnctext;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TextVarSavedData extends SavedData {
    private static final String DATA_NAME = "pnc_text_variables";

    public final Map<String, String> globalVars = new HashMap<>();
    public final Map<UUID, Map<String, String>> playerVars = new HashMap<>();

    // Client-side cache updated via S2C packet
    public static final Map<String, String> CLIENT_CACHE = new HashMap<>();

    public static TextVarSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
            new Factory<>(TextVarSavedData::new, TextVarSavedData::load),
            DATA_NAME
        );
    }

	public String getVar(UUID playerId, String rawName) {
	    if (rawName.startsWith("&&")) {
	        return globalVars.getOrDefault(rawName.substring(2), "");
	    } else if (rawName.startsWith("&") && playerId != null) {
	        return playerVars.getOrDefault(playerId, Map.of()).getOrDefault(rawName.substring(1), "");
	    }
	    return null;
	}
	
	public void setVar(UUID playerId, String rawName, String value) {
	    if (rawName.startsWith("&&")) {
	        globalVars.put(rawName.substring(2), value);
	    } else if (rawName.startsWith("&") && playerId != null) {
	        playerVars.computeIfAbsent(playerId, k -> new HashMap<>()).put(rawName.substring(1), value);
	    }
	    setDirty();
	}


    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag globals = new CompoundTag();
        globalVars.forEach(globals::putString);
        tag.put("Globals", globals);

        CompoundTag players = new CompoundTag();
        playerVars.forEach((uuid, map) -> {
            CompoundTag pTag = new CompoundTag();
            map.forEach(pTag::putString);
            players.put(uuid.toString(), pTag);
        });
        tag.put("Players", players);
        return tag;
    }

    public static TextVarSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        TextVarSavedData data = new TextVarSavedData();
        CompoundTag globals = tag.getCompound("Globals");
        globals.getAllKeys().forEach(k -> data.globalVars.put(k, globals.getString(k)));

        CompoundTag players = tag.getCompound("Players");
        players.getAllKeys().forEach(uuidStr -> {
            UUID uuid = UUID.fromString(uuidStr);
            CompoundTag pTag = players.getCompound(uuidStr);
            Map<String, String> map = new HashMap<>();
            pTag.getAllKeys().forEach(k -> map.put(k, pTag.getString(k)));
            data.playerVars.put(uuid, map);
        });
        return data;
    }
}

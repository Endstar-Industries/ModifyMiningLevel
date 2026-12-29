package li.korewa.modifymininglevel.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import li.korewa.modifymininglevel.ModifyMiningLevel;
import net.minecraft.item.Item;
import net.minecraft.item.ItemTool;
import net.minecraft.launchwrapper.Launch;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class MaterialConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(String2IntHashMap.class, new String2IntHashMap.UnsignedAdapter())
            .create();

    private static MaterialConfig config;
    private static String configPath;

    private boolean enableConfiguration;
    private final Map<String, String2IntHashMap> addons = new LinkedHashMap<>();
    private final String2IntHashMap overrideItems = new String2IntHashMap();

    private MaterialConfig() { }

    public static MaterialConfig instance() {
        if (config == null) {
            config = load();
        }

        return config;
    }

    private static MaterialConfig load() {
        File gameDir = Launch.minecraftHome != null ? Launch.minecraftHome : new File(".");
        File configFile = new File(gameDir, "config/modifymininglevel.json");
        configPath = configFile.getAbsolutePath();
        if (!configFile.exists()) {
            return createDefault(configFile, false);
        }

        try (BufferedReader reader = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8)) {
            MaterialConfig loaded = GSON.fromJson(reader, MaterialConfig.class);
            return loaded != null ? loaded : new MaterialConfig();
        } catch (IOException | JsonSyntaxException e) {
            ModifyMiningLevel.LOGGER.error("Failed to load exist config, for detail check debug log.");
            ModifyMiningLevel.LOGGER.error("Reason: {}", e.getMessage());
            ModifyMiningLevel.LOGGER.debug("Stacktrace:", e);

            return createDefault(configFile, true);
        }
    }

    private static MaterialConfig createDefault(File configFile, boolean tryCreateBackup) {
        if (tryCreateBackup) {
            try {
                Path configPath = configFile.toPath();
                Files.copy(configPath, configPath.resolveSibling("modifymininglevel.json.old"), StandardCopyOption.REPLACE_EXISTING);
                ModifyMiningLevel.LOGGER.info("Exist config is backed up and can be found as modifymininglevel.json.old");
            } catch (IOException e) {
                ModifyMiningLevel.LOGGER.error("Failed to backup exist config, for detail check debug log.");
                ModifyMiningLevel.LOGGER.error("Reason: {}", e.getMessage());
                ModifyMiningLevel.LOGGER.debug("Stacktrace:", e);
            }
        }

        MaterialConfig defaults = new MaterialConfig();
        defaults.save(configFile);
        return defaults;
    }

    /**
     * Internal method!
     */
    public void save() {
        save(MaterialConfig.configPath);
    }

    private void save(String configPath) {
        if (configPath != null && !configPath.isEmpty()) {
            save(new File(configPath));
        }
    }

    private void save(File configFile) {
        try {
            File parent = configFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (BufferedWriter writer = Files.newBufferedWriter(configFile.toPath(), StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            ModifyMiningLevel.LOGGER.error("Failed to save config, for detail check debug log.");
            ModifyMiningLevel.LOGGER.error("Reason: {}", e.getMessage());
            ModifyMiningLevel.LOGGER.debug("Reason:", e);
        }
    }

    public boolean isEnableConfiguration() {
        return this.enableConfiguration;
    }

    public String2IntHashMap getAddonMaterial(String addon) {
        return addons.computeIfAbsent(addon, k -> new String2IntHashMap());
    }

    public Set<Map.Entry<String, String2IntHashMap>> addonsEntrySet() {
        return addons.entrySet();
    }

    public int getToolHarvestLevelFromItem(Item item) {
        int override = getOverrideHarvestLevel(item);
        if (override > overrideItems.defaultReturnValue()) {
            return override;
        }
        if (item instanceof ItemTool) {
            ItemTool itemTool = (ItemTool) item;
            return addons.get("material").getInt(itemTool.getToolMaterialName());
        }
        return override;
    }

    public int getOverrideHarvestLevel(String registryName) {
        if (registryName != null && !registryName.isEmpty()) {
            return overrideItems.getInt(registryName);
        }
        return -1;
    }

    private int getOverrideHarvestLevel(Item item) {
        ResourceLocation res = item.getRegistryName();
        if (res != null) {
            return getOverrideHarvestLevel(res.toString());
        }
        return -1;
    }

    public static class String2IntHashMap extends Object2IntLinkedOpenHashMap<String> {

        private String2IntHashMap() {
            super();
            defaultReturnValue(-1);
        }

        public int putIfAbsent(String key, int value) {
            int v = getInt(key);
            if (v == -1) {
                v = put(key, value);
            }
            return v;
        }

        private static class UnsignedAdapter extends TypeAdapter<String2IntHashMap> {
            @Override
            public void write(JsonWriter out, String2IntHashMap hashmap) throws IOException {
                if (hashmap == null) {
                    out.nullValue();
                    return;
                }
                out.beginObject();
                for (Object2IntMap.Entry<String> entry : hashmap.object2IntEntrySet()) {
                    out.name(entry.getKey()).value(Math.max(0, entry.getIntValue()));
                }
                out.endObject();
            }

            @Override
            public String2IntHashMap read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String2IntHashMap map = new String2IntHashMap();
                in.beginObject();
                while (in.hasNext()) {
                    map.put(in.nextName(), Math.max(0, in.nextInt()));
                }
                in.endObject();
                return map;
            }
        }

    }

}

package li.korewa.modifymininglevel.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemTool;
import net.minecraft.launchwrapper.Launch;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MaterialConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(String2IntOpenHashMap.class, new String2IntOpenHashMap.Adapter())
            .create();

    private static MaterialConfig config;
    private static String configPath;

    private boolean enableConfiguration;
    private final Map<String, String2IntOpenHashMap> addons = new HashMap<>();
    private final String2IntOpenHashMap overrideItems = new String2IntOpenHashMap();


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
            MaterialConfig defaults = new MaterialConfig();
            defaults.save(configFile);
            return defaults;
        }

        try (BufferedReader reader = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8)) {
            MaterialConfig loaded = GSON.fromJson(reader, MaterialConfig.class);
            return loaded != null ? loaded : new MaterialConfig();
        } catch (IOException e) {
            e.printStackTrace();
            return new MaterialConfig();
        }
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
            e.printStackTrace();
        }
    }

    public boolean isEnableConfiguration() {
        return this.enableConfiguration;
    }

    public Map<String, Integer> getAddonMaterial(String addon) {
        return addons.computeIfAbsent(addon, k -> new String2IntOpenHashMap());
    }

    public Set<Map.Entry<String, String2IntOpenHashMap>> addonsEntrySet() {
        return addons.entrySet();
    }

    public int getToolHarvestLevelFromItem(Item item, int defaultValue) {
        if (item instanceof ItemTool) {
            ItemTool itemTool = (ItemTool) item;
            if (item.getRegistryName() != null && overrideItems.containsKey(item.getRegistryName().toString())) {
                return Math.max(0, overrideItems.getInt(item.getRegistryName().toString()));
            }
            return addons.get("vanilla").computeIfAbsent(itemTool.getToolMaterialName(), k -> defaultValue);
        } else {
            return 0;
        }
    }

    public static class String2IntOpenHashMap extends Object2IntOpenHashMap<String> {

        private static class Adapter extends TypeAdapter<String2IntOpenHashMap> {
            @Override
            public void write(JsonWriter out, String2IntOpenHashMap hashmap) throws IOException {
                if (hashmap == null) {
                    out.nullValue();
                    return;
                }
                out.beginObject();
                for (Object2IntMap.Entry<String> entry : hashmap.object2IntEntrySet()) {
                    out.name(entry.getKey()).value(entry.getIntValue());
                }
                out.endObject();
            }

            @Override
            public String2IntOpenHashMap read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String2IntOpenHashMap map = new String2IntOpenHashMap();
                in.beginObject();
                while (in.hasNext()) {
                    map.put(in.nextName(), in.nextInt());
                }
                in.endObject();
                return map;
            }
        }

    }

}

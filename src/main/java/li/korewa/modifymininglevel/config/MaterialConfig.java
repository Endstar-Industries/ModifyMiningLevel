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
import net.minecraft.util.ResourceLocation;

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

import static it.unimi.dsi.fastutil.HashCommon.arraySize;
import static it.unimi.dsi.fastutil.HashCommon.maxFill;

public class MaterialConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(String2DualIntHashMap.class, new String2DualIntHashMap.Adapter())
            .create();

    private static MaterialConfig config;
    private static String configPath;

    private boolean enableConfiguration;
    private final Map<String, String2DualIntHashMap> addons = new LinkedHashMap<>();
    private final String2DualIntHashMap overrideItems = new String2DualIntHashMap();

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

    public String2DualIntHashMap getAddonMaterial(String addon) {
        return addons.computeIfAbsent(addon, k -> new String2DualIntHashMap());
    }

    public String2DualIntHashMap getOverrideItems() {
        return overrideItems;
    }

    public Set<Map.Entry<String, String2DualIntHashMap>> addonsEntrySet() {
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

    public static class String2DualIntHashMap extends Object2IntLinkedOpenHashMap<String> {

        protected transient int[] defaultValue;

        private String2DualIntHashMap() {
            super();
            defaultValue = new int[n + 1];
            defaultReturnValue(-1);
        }

        public int update(String oldKey, String newKey) {
            if (oldKey.isEmpty()) {
                return 0;
            }

            if (!oldKey.equals(newKey)) {
                final int v = removeInt(oldKey);
                if (!newKey.isEmpty()) {
                    put(newKey, v);
                }
                return 1;
            }
            return -1;
        }

        public boolean update(String oldKey, String newKey, int newValue) {
            if (oldKey.isEmpty()) {
                if (!newKey.isEmpty()) {
                    put(newKey, newValue);
                }
                return false;
            }

            if (!oldKey.equals(newKey)) {
                final int v = removeInt(oldKey);
                if (!newKey.isEmpty()) {
                    put(newKey, v);
                }
                return true;
            }
            return false;
        }

        public void putIfAbsent(String key, int value) {
            if (getInt(key) == defRetValue) {
                put(key, value);
            }
            putDefault(key, value);
        }

        public int getDefaultInt(final Object k) {
            if ((( k) == null)) return containsNullKey ? defaultValue[n] : defRetValue;
            Object curr;
            final Object[] key = this.key;
            int pos;
            // The starting point.
            if (((curr = key[pos = (it.unimi.dsi.fastutil.HashCommon.mix((k).hashCode())) & mask]) == null)) return defRetValue;
            if (((k).equals(curr))) return defaultValue[pos];
            // There's always an unused entry.
            while (true) {
                if (((curr = key[pos = (pos + 1) & mask]) == null)) return defRetValue;
                if (((k).equals(curr))) return defaultValue[pos];
            }
        }

        @Override
        protected void rehash(final int newN) {
            final Object[] key = this.key;
            final int[] value = this.value;
            final int[] defaultValue = this.defaultValue;
            final int mask = newN - 1; // Note that this is used by the hashing
            // macro
            final String[] newKey = new String[newN + 1];
            final int[] newValue = new int[newN + 1];
            final int[] newDefaultValue = new int[newN + 1];
            int i = first, prev = -1, newPrev = -1, t, pos;
            final long[] link = this.link;
            final long[] newLink = new long[newN + 1];
            first = -1;
            for (int j = size; j-- != 0;) {
                if (((key[i]) == null)) pos = newN;
                else {
                    pos = (it.unimi.dsi.fastutil.HashCommon.mix((key[i]).hashCode())) & mask;
                    while (!((newKey[pos]) == null))
                        pos = (pos + 1) & mask;
                }
                newKey[pos] = (String) key[i];
                newValue[pos] = value[i];
                newDefaultValue[pos] = defaultValue[i];
                if (prev != -1) {
                    newLink[newPrev] ^= ((newLink[newPrev] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL);
                    newLink[pos] ^= ((newLink[pos] ^ ((newPrev & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L);
                    newPrev = pos;
                } else {
                    newPrev = first = pos;
                    // Special case of SET(newLink[ pos ], -1, -1);
                    newLink[pos] = -1L;
                }
                t = i;
                i = (int) link[i];
                prev = t;
            }
            this.link = newLink;
            this.last = newPrev;
            if (newPrev != -1)
                // Special case of SET_NEXT( newLink[ newPrev ], -1 );
                newLink[newPrev] |= -1 & 0xFFFFFFFFL;
            n = newN;
            this.mask = mask;
            maxFill = maxFill(n, f);
            this.key = newKey;
            this.value = newValue;
            this.defaultValue = newDefaultValue;
        }

        private void putDefault(final String k, final int v) {
            final int pos = insertDefault(k, v);
            if (pos < 0) return;
            this.defaultValue[pos] = v;
        }

        private int insertDefault(final String k, final int v) {
            int pos;
            if (((k) == null)) {
                if (containsNullKey) return n;
                containsNullKey = true;
                pos = n;
            } else {
                Object curr;
                final Object[] key = this.key;
                // The starting point.
                if (!((curr = key[pos = (it.unimi.dsi.fastutil.HashCommon.mix((k).hashCode())) & mask]) == null)) {
                    if (((curr).equals(k))) return pos;
                    while (!((curr = key[pos = (pos + 1) & mask]) == null))
                        if (((curr).equals(k))) return pos;
                }
            }
            key[pos] = k;
            defaultValue[pos] = v;
            if (size == 0) {
                first = last = pos;
                // Special case of SET_UPPER_LOWER( link[ pos ], -1, -1 );
                link[pos] = -1L;
            } else {
                link[last] ^= ((link[last] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL);
                link[pos] = ((last & 0xFFFFFFFFL) << 32) | (-1 & 0xFFFFFFFFL);
                last = pos;
            }
            if (size++ >= maxFill) rehash(arraySize(size + 1, f));
            return -1;
        }

        private static class Adapter extends TypeAdapter<String2DualIntHashMap> {
            @Override
            public void write(JsonWriter out, String2DualIntHashMap hashmap) throws IOException {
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
            public String2DualIntHashMap read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String2DualIntHashMap map = new String2DualIntHashMap();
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

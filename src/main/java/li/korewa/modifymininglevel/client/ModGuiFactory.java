package li.korewa.modifymininglevel.client;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import li.korewa.modifymininglevel.Tags;
import li.korewa.modifymininglevel.config.MaterialConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.*;

@Mod.EventBusSubscriber(modid = "modifymininglevel")
public class ModGuiFactory implements IModGuiFactory {

    private static List<ConfigCategory> addons;

    @Override
    public void initialize(Minecraft minecraftInstance) {
    }

    @Override
    public boolean hasConfigGui() {
        return MaterialConfig.instance().isEnableConfiguration();
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen) {
        List<IConfigElement> list = createMaterialElement();

        // Set allRequireMcRestart = true if ToolMaterial is only modified inside <init>
        return new GuiConfig(
                parentScreen,
                list,
                "modifymininglevel",
                false,
                false,
                "Modifiable Mining Level Config"
        );
    }

    private List<IConfigElement> createMaterialElement() {
        addons = new ArrayList<>();
        List<IConfigElement> list = new ArrayList<>();

        for (Map.Entry<String, MaterialConfig.String2IntOpenHashMap> addon: MaterialConfig.instance().addonsEntrySet()) {
            ConfigCategory category = new ConfigCategory(addon.getKey());
            for (Object2IntMap.Entry<String> entry : addon.getValue().object2IntEntrySet()) {
                Property prop = new Property(
                        entry.getKey(),
                        String.valueOf(entry.getIntValue()),
                        Property.Type.INTEGER
                );
                prop.setMinValue(0);
                category.put(entry.getKey(), prop);
            }

            addons.add(category);
            list.add(new ConfigElement(category));
        }

        return list;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return Collections.emptySet();
    }

    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!Tags.MOD_ID.equals(event.getModID()) || addons == null || addons.isEmpty()) {
            return;
        }

        MaterialConfig config = MaterialConfig.instance();
        for (ConfigCategory addon : addons) {
            for (Map.Entry<String, Property> entry : addon.getValues().entrySet()) {
                config.getAddonMaterial(addon.getName()).put(entry.getKey(), entry.getValue().getInt());
            }
        }
        config.save();
    }
}
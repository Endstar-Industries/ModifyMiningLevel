package li.korewa.modifymininglevel.client;

import li.korewa.modifymininglevel.Tags;
import li.korewa.modifymininglevel.config.CustomProperty;
import li.korewa.modifymininglevel.config.MaterialConfig;
import li.korewa.modifymininglevel.utils.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.*;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.util.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ModGuiFactory implements IModGuiFactory {

    private static final String CATEGORY_GENERAL = "general";
    private static final String CATEGORY_MATERIAL = "material";

    @Override
    public void initialize(Minecraft minecraftInstance) { }

    @Override
    public boolean hasConfigGui() {
        return MaterialConfig.instance().isEnableConfiguration();
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen) {
        return new GuiConfig(
                parentScreen,
                createConfigElement(),
                Tags.MOD_ID,
                false,
                false,
                "Modifiable Mining Level Config"
        );
    }

    private List<IConfigElement> createConfigElement() {
        List<IConfigElement> list = new ArrayList<>();
        list.add(new DummyConfigElement.DummyCategoryElement(
                "mmlGeneral",
                "mml.configgui.general",
                GeneralEntry.class));
        list.add(new DummyConfigElement.DummyCategoryElement(
                "mmlMaterial",
                "mml.configgui.material",
                MaterialEntry.class));
        list.add(new DummyConfigElement.DummyListElement(
                "mmlOverrideEntry",
                MaterialConfig.instance().getOverrideItems().keySet().toArray(),
                ConfigGuiType.CONFIG_CATEGORY,
                "mml.configgui.overrideEntry")
                .setCustomEditListEntryClass(OverrideEntry.class)
                .setConfigEntryClass(ArrayEntry.class)
        );

        return list;
    }

    public static class GeneralEntry extends GuiConfigEntries.CategoryEntry {

        public GeneralEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList, IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
        }

        @Override
        protected GuiScreen buildChildScreen()
        {
            return new GuiConfig(
                    this.owningScreen,
                    createElements(),
                    this.owningScreen.modID,
                    CATEGORY_GENERAL,
                    false,
                    false,
                    this.owningScreen.title
            );
        }

        private List<IConfigElement> createElements() {
            List<IConfigElement> list = new ArrayList<>();

            return list;
        }

    }

    public static class MaterialEntry extends GuiConfigEntries.CategoryEntry {

        public MaterialEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList, IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
        }

        @Override
        protected GuiScreen buildChildScreen()
        {
            return new GuiConfig(
                    this.owningScreen,
                    createElements(),
                    this.owningScreen.modID,
                    CATEGORY_MATERIAL,
                    false,
                    false,
                    this.owningScreen.title
            );
        }

        private List<IConfigElement> createElements() {
            List<IConfigElement> list = new ArrayList<>();

            for (Map.Entry<String, MaterialConfig.String2DualIntHashMap> addon: MaterialConfig.instance().addonsEntrySet()) {
                ConfigCategory category = new ConfigCategory(addon.getKey());
                for (String key : addon.getValue().keySet()) {
                    Property prop = new CustomProperty.MaterialProperty(
                            addon.getValue(),
                            key
                    );
                    category.put(key, prop);
                }
                list.add(new ConfigElement(category));
            }

            return list;
        }

    }

    public static class ArrayEntry extends GuiConfigEntries.ArrayEntry {

        public ArrayEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList, IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
        }

        @Override
        public boolean saveConfigElement() {
            if (enabled() && isChanged())
            {
                this.configElement.set(currentValues);
                MaterialConfig.instance().getOverrideItems().clear();
                for (Object value: currentValues) {
                    if (value instanceof Pair.ObjectInt) {
                        Pair.ObjectInt<String> pair = (Pair.ObjectInt<String>) value;
                        if (pair.key().isEmpty()) {
                            continue;
                        }
                        MaterialConfig.instance().getOverrideItems().put(pair.key(), pair.valueInt());
                    }
                }
                MaterialConfig.instance().save();
            }
            return false;
        }
    }

    public static class OverrideEntry extends GuiEditArrayEntries.BaseEntry {

        protected final GuiTextField registryValue;
        protected final GuiTextField harvestLevelValue;

        public OverrideEntry(GuiEditArray owningScreen, GuiEditArrayEntries owningEntryList, IConfigElement configElement, Object value)
        {
            super(owningScreen, owningEntryList, configElement);
            this.registryValue = new GuiTextField(0, owningEntryList.getMC().fontRenderer, owningEntryList.width / 4 + 1, 0, owningEntryList.controlWidth - owningEntryList.controlWidth / 2 - 3, 16);
            this.registryValue.setMaxStringLength(10000);
            this.harvestLevelValue = new GuiTextField(1, owningEntryList.getMC().fontRenderer, owningEntryList.width / 4 + owningEntryList.controlWidth / 2 + 1, 0, owningEntryList.controlWidth - owningEntryList.controlWidth / 2 - 3, 16);
            if (value instanceof Pair.ObjectInt) {
                this.registryValue.setText(((Pair.ObjectInt<String>) value).key());
                this.harvestLevelValue.setText(String.valueOf(MaterialConfig.instance().getOverrideHarvestLevel(this.registryValue.getText())));
            } else {
                this.registryValue.setText(value.toString());
                this.harvestLevelValue.setText(String.valueOf(MaterialConfig.instance().getOverrideHarvestLevel(value.toString())));
            }
            this.isValidated = true;
        }

        @Override
        public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partial)
        {
            super.drawEntry(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected, partial);
            if (configElement.isListLengthFixed() || slotIndex != owningEntryList.listEntries.size() - 1)
            {
                this.registryValue.setVisible(true);
                this.registryValue.y = y + 1;
                this.registryValue.drawTextBox();
                this.harvestLevelValue.setVisible(true);
                this.harvestLevelValue.y = y + 1;
                this.harvestLevelValue.drawTextBox();
            }
            else {
                this.registryValue.setVisible(false);
                this.harvestLevelValue.setVisible(false);
            }
        }

        @Override
        public void keyTyped(char eventChar, int eventKey)
        {
            if (owningScreen.enabled || eventKey == Keyboard.KEY_LEFT || eventKey == Keyboard.KEY_RIGHT
                    || eventKey == Keyboard.KEY_HOME || eventKey == Keyboard.KEY_END)
            {
                this.registryValue.textboxKeyTyped((owningScreen.enabled ? eventChar : Keyboard.CHAR_NONE), eventKey);

                String validChars = "0123456789";
                String before = this.harvestLevelValue.getText();
                if (validChars.contains(String.valueOf(eventChar))
                        || (!before.startsWith("-") && this.harvestLevelValue.getCursorPosition() == 0 && eventChar == '-')
                        || eventKey == Keyboard.KEY_BACK || eventKey == Keyboard.KEY_DELETE
                        || eventKey == Keyboard.KEY_LEFT || eventKey == Keyboard.KEY_RIGHT || eventKey == Keyboard.KEY_HOME || eventKey == Keyboard.KEY_END)
                    this.harvestLevelValue.textboxKeyTyped((owningScreen.enabled ? eventChar : Keyboard.CHAR_NONE), eventKey);

                if (!harvestLevelValue.getText().trim().isEmpty() && !harvestLevelValue.getText().trim().equals("-"))
                {
                    try
                    {
                        Long.parseLong(harvestLevelValue.getText().trim());
                        this.isValidValue = true;
                    }
                    catch (Throwable e)
                    {
                        this.isValidValue = false;
                    }
                }
                else
                    this.isValidValue = false;
            }
        }

        @Override
        public void updateCursorCounter()
        {
            this.registryValue.updateCursorCounter();
            this.harvestLevelValue.updateCursorCounter();
        }

        @Override
        public void mouseClicked(int x, int y, int mouseEvent)
        {
            this.registryValue.mouseClicked(x, y, mouseEvent);
            this.harvestLevelValue.mouseClicked(x, y, mouseEvent);
        }

        @Override
        public Object getValue()
        {
            int i = -1;
            try {
                i = Integer.parseInt(this.harvestLevelValue.getText().trim());
            } catch (NumberFormatException ignored) { }

            return new Pair.ObjectInt<>(this.registryValue.getText().trim(), i);
        }

    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!Tags.MOD_ID.equals(event.getModID())) {
            return;
        }

        MaterialConfig.instance().save();
    }
}
package li.korewa.modifymininglevel.config;

import net.minecraftforge.common.config.Property;

public class CustomProperty  {

    private CustomProperty() { }

    public static class MaterialProperty extends Property {

        private final MaterialConfig.String2DualIntHashMap addon;

        public MaterialProperty(MaterialConfig.String2DualIntHashMap addon, String name) {
            super(name, String.valueOf(addon.getInt(name)), Type.INTEGER);
            setDefaultValue(addon.getDefaultInt(name));
            this.addon = addon;
        }

        public void set(int value) {
            this.addon.put(getName(), value);
            super.set(value);
        }

    }

}

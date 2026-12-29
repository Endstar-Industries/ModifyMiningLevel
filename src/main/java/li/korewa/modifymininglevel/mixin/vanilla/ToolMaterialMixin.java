package li.korewa.modifymininglevel.mixin.vanilla;

import li.korewa.modifymininglevel.config.MaterialConfig;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.ToolMaterial.class)
public abstract class ToolMaterialMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onMaterialInit(String enumName, int ordinal, int harvestLevel, int maxUses, float efficiency, float damageVsEntity, int enchantability, CallbackInfo ci) {
        MaterialConfig.instance().getAddonMaterial("material").putIfAbsent(enumName, harvestLevel);
    }

}

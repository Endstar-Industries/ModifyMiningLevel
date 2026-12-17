package li.korewa.modifymininglevel.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import li.korewa.modifymininglevel.config.MaterialConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemTool.class)
public abstract class ItemToolMixin {

    @ModifyReturnValue(method = "getHarvestLevel", at = @At("RETURN"), remap = false)
    // Forge implementation, no remap needed kek
    private int getHarvestLevelFromConfig(int original, @Local(argsOnly = true) ItemStack stack) {
        return MaterialConfig.instance().getToolHarvestLevelFromItem(stack.getItem(), original);
    }

}

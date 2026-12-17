package li.korewa.modifymininglevel.mixin.tconstruct;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import li.korewa.modifymininglevel.config.MaterialConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.materials.HeadMaterialStats;
import slimeknights.tconstruct.library.materials.IMaterialStats;
import slimeknights.tconstruct.library.materials.Material;

@Mixin(value = Material.class, remap = false)
public class MaterialMixin {

    @Shadow
    @Final
    public String identifier;

    @ModifyReturnValue(method = "getStatsOrUnknown", at = @At("TAIL"))
    private <T extends IMaterialStats> T getStatsOrUnknown(T original) {
        if (original instanceof HeadMaterialStats) {
            HeadMaterialStats stats = (HeadMaterialStats) original;
            int configStat = MaterialConfig.instance().getAddonMaterial("tconstruct").get(this.identifier);
            if (stats.harvestLevel == configStat) {
                return original;
            } else {
                return (T) new HeadMaterialStats(stats.durability, stats.miningspeed, stats.attack, configStat);
            }
        }
        return original;
    }

}

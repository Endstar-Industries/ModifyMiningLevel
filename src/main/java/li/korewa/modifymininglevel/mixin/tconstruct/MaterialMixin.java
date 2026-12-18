package li.korewa.modifymininglevel.mixin.tconstruct;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import li.korewa.modifymininglevel.config.MaterialConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.materials.HeadMaterialStats;
import slimeknights.tconstruct.library.materials.IMaterialStats;
import slimeknights.tconstruct.library.materials.Material;

@Mixin(value = Material.class, remap = false)
public abstract class MaterialMixin {

    @Shadow(remap = false)
    @Final
    public String identifier;

    @ModifyReturnValue(method = "getStatsOrUnknown", at = @At("TAIL"), remap = false)
    private <T extends IMaterialStats> T getStatsOrUnknown(T original) {
        if (!(original instanceof HeadMaterialStats)) {
            return original;
        }

        HeadMaterialStats stats = (HeadMaterialStats) original;
        int configStat = MaterialConfig.instance().getAddonMaterial("tconstruct").getInt(this.identifier);
        if (stats.harvestLevel == configStat) {
            return original;
        }

        return (T) new HeadMaterialStats(stats.durability, stats.miningspeed, stats.attack, configStat);
    }

}

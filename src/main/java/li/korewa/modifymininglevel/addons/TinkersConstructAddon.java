package li.korewa.modifymininglevel.addons;

import li.korewa.modifymininglevel.Tags;
import li.korewa.modifymininglevel.config.MaterialConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.library.events.MaterialEvent;
import slimeknights.tconstruct.library.materials.HeadMaterialStats;
import slimeknights.tconstruct.library.materials.IMaterialStats;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TinkersConstructAddon {

    private TinkersConstructAddon() { }

    @SubscribeEvent
    @Optional.Method(modid = "tconstruct")
    public static void onTinkerMaterial(MaterialEvent.StatRegisterEvent<IMaterialStats> e) {
        if (!(e.stats instanceof HeadMaterialStats)) {
            return;
        }

        MaterialConfig.instance().getAddonMaterial("tconstruct")
                .putIfAbsent(e.material.identifier, ((HeadMaterialStats) e.stats).harvestLevel);
    }

}

package net.warden7.tutorialmod.worldgen.dimension.portal;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.portal.api.CustomPortalBuilder;

public class IronPortal {
    private IronPortal(){}

    public static void register(){
        CustomPortalBuilder.beginPortal()
                .frameBlock(Blocks.IRON_BLOCK)
                .lightWithItem(Items.IRON_INGOT)
                .destDimID(TutorialMod.id("dirt_dim"))
                .tintColor(200, 200, 200)
                .setPortalSearchYRange(32, 64)
                .registerPortal();
    }
}

package net.warden7.tutorialmod.tab;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.item.ModItems;

public class ModCreativeModTabs {

    public static final CreativeModeTab TUTORIAL_MOD_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            TutorialMod.id("tutorial_mod_tab"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(ModItems.FLUORITE))
                    .title(Component.translatable("tab.tutorialmod.tutorial_mod_tab"))
                    .displayItems((parameters, output) -> {

                        //items
                        output.accept(ModItems.FLUORITE);
                        output.accept(ModItems.FLUORITE_RAW);
                        output.accept(ModItems.FIRESTICK);
                        output.accept(ModItems.CAPYBARA_SPAWN_EGG);


                        //blocks
                        output.accept(ModBlocks.BISMUTH_BLOCK);
                        output.accept(ModBlocks.RAW_BISMUTH_BLOCK);
                        output.accept(ModBlocks.BISMUTH_ORE);
                        output.accept(ModBlocks.BISMUTH_DEEPSLATE_ORE);
                        output.accept(ModBlocks.BISMUTH_NETHER_ORE);
                        output.accept(ModBlocks.BISMUTH_END_ORE);



                    })
                    .build()
    );

    public static void registerTabs(){
        TutorialMod.LOGGER.info("Registering Mod Tabs for " + TutorialMod.MOD_ID);



    }
}

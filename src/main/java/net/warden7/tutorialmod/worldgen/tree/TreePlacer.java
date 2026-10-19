package net.warden7.tutorialmod.worldgen.tree;


import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.worldgen.tree.Placer.BentTrunkPlacer;
import net.warden7.tutorialmod.worldgen.tree.Placer.DomeFoliagePlacer;
import net.warden7.tutorialmod.mixin.FoliagePlacerTypeInvoker;
import net.warden7.tutorialmod.mixin.TrunkPlacerTypeInvoker;

public class TreePlacer {
    public static TrunkPlacerType<BentTrunkPlacer> BENT_TRUNK;
    public static FoliagePlacerType<DomeFoliagePlacer> DOME_FOLIAGE;

    public static void register() {

        BENT_TRUNK = Registry.register(
                BuiltInRegistries.TRUNK_PLACER_TYPE,
                TutorialMod.id("bent_trunk"),
                new TrunkPlacerType<>(BentTrunkPlacer.CODEC)
        );

        DOME_FOLIAGE = Registry.register(
                BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                TutorialMod.id("dome_foliage"),
                new FoliagePlacerType<>(DomeFoliagePlacer.CODEC)
        );
    }
}

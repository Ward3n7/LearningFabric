package net.warden7.tutorialmod;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.warden7.tutorialmod.block.ModBlocks;
import net.warden7.tutorialmod.command.ModCommands;
import net.warden7.tutorialmod.entity.AnimalEntities;
import net.warden7.tutorialmod.entity.custom.CapybaraEntity;
import net.warden7.tutorialmod.item.ModItems;
import net.warden7.tutorialmod.tab.ModCreativeModTabs;
import net.warden7.tutorialmod.worldgen.biome.terrain.CaveNoise;
import net.warden7.tutorialmod.worldgen.biome.terrain.GiantCavernCarver;
import net.warden7.tutorialmod.worldgen.dimension.portal.IronPortal;
import net.warden7.tutorialmod.worldgen.tree.TreePlacer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TutorialMod implements ModInitializer {
	public static final String MOD_ID = "tutorialmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ModItems.registerModItems(); // register items
		ModCreativeModTabs.registerTabs(); // register tabs
		ModBlocks.registerModBlocks(); // register blocks
		ModCommands.register(); // custom commands
		TreePlacer.register(); // custom trunk tree
		IronPortal.register(); // custom portal ignition
		AnimalEntities.registerModEntities();

//		BiomeModifications.addFeature(
//				BiomeSelectors.foundInOverworld(),
//				GenerationStep.Decoration.VEGETAL_DECORATION,
//				CurvedOakTreeFeatures.CURVED_OAK_PLACED
//		);

		Registry.register(
				BuiltInRegistries.CARVER_TYPE,
				TutorialMod.id("cave_noise"),
				CaveNoise.CODEC
		);

		Registry.register(
				BuiltInRegistries.CARVER_TYPE,
				TutorialMod.id("giant_cavern"),
				GiantCavernCarver.MAP_CODEC
		);

		FabricDefaultAttributeRegistry.register(AnimalEntities.CAPYBARA, CapybaraEntity.createAttributes());


	}

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(MOD_ID, name);
	}
}

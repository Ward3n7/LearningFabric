package net.warden7.tutorialmod.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.entity.AnimalEntities;
import net.warden7.tutorialmod.item.custom.FireStick;

import java.util.function.Function;

public class ModItems {

    public static final Item FLUORITE = registerItem("fluorite", Item::new);
    public static final Item FLUORITE_RAW = registerItem("fluorite_raw", Item::new);
    public static String mode = "fireball";
    public static final Item FIRESTICK = registerItem("firestick", properties -> new FireStick(properties
            .durability(12)
            .stacksTo(1)));

    public static final Item CAPYBARA_SPAWN_EGG = registerItem("capybara_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(AnimalEntities.CAPYBARA)));

    private static Item registerItem(String name, Function<Item.Properties, Item> function){

        return Registry.register(BuiltInRegistries.ITEM,
                TutorialMod.id(name),
                function.apply(new Item.Properties()
                        .setId(ResourceKey.create(Registries.ITEM, TutorialMod.id(name)))));
    }

    public static void registerModItems() {
        TutorialMod.LOGGER.info("Registering Mod Items for " + TutorialMod.MOD_ID);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FLUORITE);
            output.accept(FLUORITE_RAW);
        });

    }

}

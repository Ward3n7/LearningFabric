package net.warden7.tutorialmod.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.warden7.tutorialmod.TutorialMod;
import net.warden7.tutorialmod.entity.custom.CapybaraEntity;

public class AnimalEntities {

    public static final ResourceKey<EntityType<?>> CAPYBARA_KEY = ResourceKey.create(Registries.ENTITY_TYPE,
            TutorialMod.id("capybara"));

    public static final EntityType<CapybaraEntity> CAPYBARA = Registry.register(BuiltInRegistries.ENTITY_TYPE,
            TutorialMod.id("capybara"),
            EntityType.Builder.of(CapybaraEntity::new, MobCategory.CREATURE).sized(0.75f, 0.5f).build(CAPYBARA_KEY));

    public static void registerModEntities() {

    }

}

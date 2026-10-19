package net.warden7.tutorialmod.item.custom;

import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.warden7.tutorialmod.item.ModItems;

public class FireStick extends Item {
    public FireStick(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(stack)){
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()){

            Vec3 direction = player.getLookAngle();

            AbstractHurtingProjectile projectile = switch (ModItems.mode) {
                case "fireball" -> new LargeFireball(
                        level, player, direction, 3
                );

                case "wither" -> new WitherSkull(
                        level, player, direction
                );

                case "dragon" -> new DragonFireball(
                        level, player, direction
                );

                default -> throw new IllegalStateException(
                        "Unknown FireStick mode: " + ModItems.mode
                );
            };

            Vec3 spawnPosition = player.getEyePosition()
                    .add(direction.scale(1.0));

            projectile.setPos(
                    spawnPosition.x,
                    spawnPosition.y,
                    spawnPosition.z
            );

            if (level.addFreshEntity(projectile)) {
                player.getCooldowns().addCooldown(stack, 40);
            }
        }

        return InteractionResult.SUCCESS;
    }

}

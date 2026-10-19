package net.warden7.tutorialmod.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.warden7.tutorialmod.item.ModItems;

public class ModCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, buildContext, selection) -> {
                    dispatcher.register(
                            Commands.literal("firestick")
                                    .then(Commands.literal("mode")
                                            .executes(context -> {
                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "Current FireStick mode: "
                                                                        + ModItems.mode
                                                        ),
                                                        false
                                                );
                                                return 1;
                                            })

                                            // Large explosive fireball
                                            .then(Commands.literal("fireball")
                                                    .executes(context ->
                                                            setMode(
                                                                    context.getSource(),
                                                                    "fireball"
                                                            )))

                                            // Wither skull
                                            .then(Commands.literal("wither")
                                                    .executes(context ->
                                                            setMode(
                                                                    context.getSource(),
                                                                    "wither"
                                                            )))

                                            // Dragon fireball
                                            .then(Commands.literal("dragon")
                                                    .executes(context ->
                                                            setMode(
                                                                    context.getSource(),
                                                                    "dragon"
                                                            )))
                                    )
                    );
                }
        );
    }

    private static int setMode(
            CommandSourceStack source,
            String mode
    ) {
        ModItems.mode = mode;

        source.sendSuccess(
                () -> Component.literal(
                        "FireStick mode changed to: " + mode
                ),
                false
        );

        return 1;
    }
}

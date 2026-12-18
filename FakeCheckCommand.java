package com.example.fakecheck;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public final class FakeCheckCommand {
    private FakeCheckCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                ClientCommandManager.literal("fakecheck")
                    .executes(ctx -> {
                        FakeCheckState.start(FakeCheckState.DEFAULT_SECONDS);
                        return 1;
                    })
                    .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(5, 86400))
                        .executes(ctx -> {
                            FakeCheckState.start(IntegerArgumentType.getInteger(ctx, "seconds"));
                            return 1;
                        }))
                    .then(ClientCommandManager.literal("stop")
                        .executes(ctx -> {
                            FakeCheckState.freeze();
                            return 1;
                        }))
                    .then(ClientCommandManager.literal("off")
                        .executes(ctx -> {
                            FakeCheckState.off();
                            return 1;
                        }))
                    .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 86400))
                            .executes(ctx -> {
                                FakeCheckState.add(IntegerArgumentType.getInteger(ctx, "seconds"));
                                return 1;
                            })))
            );

            dispatcher.register(
                ClientCommandManager.literal("fakenick")
                    .then(ClientCommandManager.argument("nickname", StringArgumentType.word())
                        .executes(ctx -> {
                            FakeNickState.set(StringArgumentType.getString(ctx, "nickname"));
                            return 1;
                        }))
                    .then(ClientCommandManager.literal("reset")
                        .executes(ctx -> {
                            FakeNickState.reset();
                            return 1;
                        }))
            );
        });
    }
}

package com.hoanganh.creativemortal;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod(CreativeMortalMod.MOD_ID)
public class CreativeMortalMod {
    public static final String MOD_ID = "creative_mortal";

    // Danh sách lưu trữ UUID của những người chơi đang bị bật cơ chế "biết đau"
    public static final Set<UUID> mortalPlayers = new HashSet<>();

    public CreativeMortalMod() {
        // Đăng ký lớp này vào Event Bus của Forge để lắng nghe các sự kiện hệ thống
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        registerCommand(event.getDispatcher());
    }

    private void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Xây dựng cú pháp lệnh chat: /creativemortal <tên_người_chơi>
        dispatcher.register(Commands.literal("creativemortal")
                .requires(source -> source.hasPermission(2)) // Chỉ OP (Admin) mới có quyền gõ lệnh này
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(context -> {
                            ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "target");
                            UUID uuid = targetPlayer.getUUID();

                            if (mortalPlayers.contains(uuid)) {
                                // Nếu đang bật -> Tắt đi, trả về Creative bất tử nguyên bản
                                mortalPlayers.remove(uuid);
                                context.getSource().sendSystemMessage(Component.literal(
                                        "Disabled Mortal Creative for " + targetPlayer.getScoreboardName()
                                ));
                                targetPlayer.sendSystemMessage(Component.literal("Your Mortal Creative has been disabled. You are now truly immortal!"));
                            } else {
                                // Nếu đang tắt -> Bật lên, ép sang Creative và đưa vào danh sách biết đau
                                mortalPlayers.add(uuid);
                                targetPlayer.setGameMode(GameType.CREATIVE); // Ép GameMode sang Creative gốc

                                context.getSource().sendSystemMessage(Component.literal(
                                        "Enabled Mortal Creative for " + targetPlayer.getScoreboardName()
                                ));
                                targetPlayer.sendSystemMessage(Component.literal("Your GameMode set to Creative, but you are mortal now! Take care!"));
                            }
                            return 1;
                        })
                )
        );
    }
}
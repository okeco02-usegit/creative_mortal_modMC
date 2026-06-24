package com.hoanganh.creativemortal.mixin;

import com.hoanganh.creativemortal.CreativeMortalMod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.mixin.Mixin;
import org.spongepowered.mixin.Shadow;
import org.spongepowered.mixin.injection.At;
import org.spongepowered.mixin.injection.Redirect;

@Mixin(ForgeGui.class)
public abstract class ForgeGuiMixin {

    @Shadow public abstract Minecraft getMinecraft();

    // Tìm đến tất cả những chỗ ForgeGui đi kiểm tra xem người chơi có phải Creative hay không để ẩn thanh máu
    @Redirect(
            method = "renderHealth",
            at = @At(value = "INVOKE", target = "net/minecraft/client/player/LocalPlayer;isCreative()Z")
    )
    private boolean redirectIsCreativeForHealth(net.minecraft.client.player.LocalPlayer player) {
        // Nếu người chơi đang bật chế độ Creative phàm trần, lừa hệ thống UI trả về false (như Survival) để nó vẽ máu
        if (CreativeMortalMod.mortalPlayers.contains(player.getUUID())) {
            return false;
        }
        return player.isCreative(); // Nếu không bật mod, giữ nguyên gốc
    }

    // Tương tự, lừa hệ thống vẽ thanh giáp (Armor) hiển thị lên màn hình HUD
    @Redirect(
            method = "renderArmor",
            at = @At(value = "INVOKE", target = "net/minecraft/client/player/LocalPlayer;isCreative()Z")
    )
    private boolean redirectIsCreativeForArmor(net.minecraft.client.player.LocalPlayer player) {
        if (CreativeMortalMod.mortalPlayers.contains(player.getUUID())) {
            return false;
        }
        return player.isCreative();
    }
}
package com.hoanganh.creativemortal.mixin;

import com.hoanganh.creativemortal.CreativeMortalMod;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.mixin.Mixin;
import org.spongepowered.mixin.injection.At;
import org.spongepowered.mixin.injection.Inject;
import org.spongepowered.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @SuppressWarnings("constant")
    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void onIsInvulnerableTo(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        // Cách ép kiểu chuẩn Mixin để giải quyết cảnh báo ClassCastException của IntelliJ
        Player player = (Player) (Object) this;

        if (CreativeMortalMod.mortalPlayers.contains(player.getUUID())) {
            // Nếu rơi ra khỏi thế giới (Void), giữ nguyên bất tử để tránh bug rơi tự do vô hạn
            if (source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) {
                return;
            }

            // Ép hệ thống nhận diện: Không bất tử! Có nhận sát thương!
            cir.setReturnValue(false);
        }
    }
}
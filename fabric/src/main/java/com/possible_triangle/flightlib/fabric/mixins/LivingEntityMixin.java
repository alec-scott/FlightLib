package com.possible_triangle.flightlib.fabric.mixins;

import com.possible_triangle.flightlib.api.FlightAction;
import com.possible_triangle.flightlib.api.IFlightApi;
import com.possible_triangle.flightlib.api.IJetpack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 26.1 port: the jetpack swim boost. NeoForge raises its swim_speed attribute; the 1.20 Fabric code used Porting Lib's
 * porting_lib:swim_speed, which doesn't exist on 26.1, so the boost did nothing. This scales the swim input in
 * travelInWater by (1 + swimModifier) while the jetpack is boosting underwater, which is what the attribute did.
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @ModifyArg(
            method = "travelInWater",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"),
            index = 0
    )
    private float flightlib$swimBoost(float speed) {
        if (!((Object) this instanceof Player player)) return speed;
        IJetpack.Context context = IFlightApi.Companion.getINSTANCE().findActiveJetpack(player);
        if (context == null) return speed;
        if (IFlightApi.Companion.getINSTANCE().currentAction(context) != FlightAction.BOOST_SWIMMING) return speed;
        double modifier = context.getJetpack().swimModifier(context);
        return modifier > 0 ? (float) (speed * (1 + modifier)) : speed;
    }
}

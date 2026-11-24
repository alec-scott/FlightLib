package com.possible_triangle.flightlib.fabric.compat

import com.possible_triangle.flightlib.api.IFlightApi
import com.possible_triangle.flightlib.api.ISource
import com.possible_triangle.flightlib.api.sources.TrinketsSource
import com.possible_triangle.flightlib.platform.Services
import eu.pb4.trinkets.api.TrinketsApi
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

// 26.1 port: written against Trinkets Updated (Patbox, eu.pb4.trinkets, mod id "trinkets_updated", provides
// "trinkets"), the 26.1 continuation of Trinkets. Cosmetic and vanity-only slots are skipped (canApplyEffects).
object TrinketsCompat {
    @JvmStatic
    fun register() {
        if (!Services.PLATFORM.isModLoaded("trinkets")) return

        IFlightApi.INSTANCE.addSourceProvider(::getTrinketsStacks)
    }

    private fun getTrinketsStacks(entity: LivingEntity): List<Pair<ItemStack, ISource>> {
        val stacks = mutableListOf<Pair<ItemStack, ISource>>()
        TrinketsApi.getAttachment(entity).forEach { access, stack ->
            if (!stack.isEmpty && TrinketsApi.canApplyEffects(stack, access, entity)) {
                stacks += stack to TrinketsSource(access.index(), stack)
            }
        }
        return stacks
    }
}

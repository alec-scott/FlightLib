package com.possible_triangle.flightlib.fabric

import com.possible_triangle.flightlib.api.IFlightApi
import com.possible_triangle.flightlib.api.IJetpack
import net.minecraft.world.item.ItemStack

object FabricSources {
    @JvmStatic
    fun register() {
        // 26.1 port: the 1.21 providers hand over ItemStacks (equipment, Trinkets), not Items as the 1.20 Fabric code
        // expected, so look at the stack's item. Without this no jetpack was ever found on Fabric.
        IFlightApi.INSTANCE.addSourceCaster {
            listOf {
                when (it) {
                    is ItemStack -> it.item as? IJetpack
                    is IJetpack -> it
                    else -> null
                }
            }
        }
    }
}

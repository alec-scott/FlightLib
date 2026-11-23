package com.possible_triangle.flightlib.logic

import com.mojang.blaze3d.platform.InputConstants
import com.possible_triangle.flightlib.FlightLibNetwork
import com.possible_triangle.flightlib.api.Constants
import com.possible_triangle.flightlib.api.FlightKey
import com.possible_triangle.flightlib.logic.network.KeysSyncEvent
import net.minecraft.client.KeyMapping
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import java.util.*
import java.util.function.Consumer

object ControlManager {
    internal fun isPressed(
        key: FlightKey,
        entity: LivingEntity,
    ): Boolean {
        if (entity !is ISettingsStorage) return false
        return entity.isPressed(key)
    }

    internal fun setKey(
        entity: LivingEntity,
        key: FlightKey,
        pressed: Boolean,
    ) {
        if (entity !is ISettingsStorage) return
        entity.setKey(key, pressed)
    }

    @JvmStatic
    fun registerKeybinds(registry: Consumer<KeyMapping>) {
        // 26.1: key categories are registered objects; label key is "key.category.flightlib.jetpack"
        val category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "jetpack"))
        FlightKey.entries.forEach { key ->
            key.binding =
                if (key.register) {
                    Optional.of(
                        KeyMapping(
                            "key.jetpack.${key.name.lowercase()}.description",
                            InputConstants.Type.KEYSYM,
                            key.defaultKey ?: -1,
                            category,
                        ),
                    )
                } else {
                    Optional.empty()
                }

            key.binding.ifPresent {
                registry.accept(it)
            }
        }
    }

    fun load(player: ServerPlayer) {
        val keys = player.`flightlib$get`()
        val event = KeysSyncEvent(keys)
        FlightLibNetwork.KEYS_SYNC.send(player, event)
    }
}

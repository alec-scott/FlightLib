package com.possible_triangle.flightlib.fabric.mixins;

import com.possible_triangle.flightlib.api.FlightKey;
import com.possible_triangle.flightlib.fabric.FabricDataAttachments;
import com.possible_triangle.flightlib.logic.ISettingsStorage;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public class PlayerMixin implements ISettingsStorage {

    @Override
    public void flightlib$set(Map<FlightKey, Boolean> settings) {
        var self = (Player) (Object) this;
        self.setAttached(FabricDataAttachments.SETTINGS_ATTACHMENT, settings);
    }

    @Override
    public Map<FlightKey, Boolean> flightlib$get() {
        var self = (Player) (Object) this;
        // 26.1 port: getAttached returns null for players without saved settings (crashed the join); create the default
        return self.getAttachedOrCreate(FabricDataAttachments.SETTINGS_ATTACHMENT);
    }

}

package com.possible_triangle.flightlib.fabric;

import com.possible_triangle.flightlib.init.CommonClass;
import com.possible_triangle.flightlib.logic.ControlManager;
import com.possible_triangle.flightlib.logic.JetpackLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class FabricEntrypoint implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();

        FabricSources.register();
        // TrinketsCompat.register(); // 26.1 port: Trinkets has no 26.1.2 build yet; see PORTING-26.1.md

        ServerTickEvents.START_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(JetpackLogic.INSTANCE::onTick)
        );

        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) ->
                ControlManager.INSTANCE.load(listener.player)
        );
    }

}

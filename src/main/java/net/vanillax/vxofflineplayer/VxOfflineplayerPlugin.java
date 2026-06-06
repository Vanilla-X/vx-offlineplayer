package net.vanillax.vxofflineplayer;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.vanillax.vxofflineplayer.command.OfflinePlayerCommandsBrigadier;
import org.bukkit.plugin.java.JavaPlugin;

public final class VxOfflineplayerPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        OfflinePlayerAPI api = new OfflinePlayerAPI();
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> OfflinePlayerCommandsBrigadier.register(event.registrar(), this, api));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}

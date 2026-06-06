package net.vanillax.vxofflineplayer.command;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.strokkur.commands.*;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import net.vanillax.vxofflineplayer.OfflinePlayerAPI;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Command("offlineplayer")
@Aliases({"offline"})
@Description("Manage offline player data")
@Permission("offlineplayer")
public class OfflinePlayerCommands {

    private static final Logger log = LoggerFactory.getLogger(OfflinePlayerCommands.class);
    private final Plugin owningPlugin;
    private final OfflinePlayerAPI api;

    public OfflinePlayerCommands(Plugin owningPlugin, OfflinePlayerAPI api) {
        this.owningPlugin = owningPlugin;
        this.api = api;
    }

    @Executes
    @Permission("offlineplayer.info")
    public void execInfo(CommandSender sender, PlayerProfile playerProfile) {
        runCommand(sender, () -> {
            if(!canView(playerProfile)) {
                sender.sendRichMessage("<red>That player is not available");
                return;
            }

            Report report = api.read(playerProfile.getId(), readableNBT -> {
                float health = api.getHealth(readableNBT);
                GameMode gameMode = api.getGameMode(readableNBT);
                Location location = api.getLocation(readableNBT);

                return new Report(health, gameMode, location);
            });

            sender.sendRichMessage("<gray>Health: <green>" + report.health());
            sender.sendRichMessage("<gray>Gamemode: <green>" + report.gameMode().name());
            sender.sendRichMessage("<gray>Position:");
            sender.sendRichMessage("<gray>- World: <green>" + report.location().getWorld().key().asMinimalString());
            sender.sendRichMessage("<gray>- X: <green>" + report.location().getX());
            sender.sendRichMessage("<gray>- Y: <green>" + report.location().getY());
            sender.sendRichMessage("<gray>- Z: <green>" + report.location().getZ());
        });
    }

    @Executes
    @Permission("offlineplayer.tp")
    public void execTeleportTo(CommandSender sender, @Executor Player player, PlayerProfile playerProfile, @Literal String tp) {
        runCommand(sender, () -> {
            if(!canView(playerProfile)) {
                sender.sendRichMessage("<red>That player is not available");
                return;
            }

            Location location = api.read(playerProfile.getId(), api::getLocation);
            Future<Boolean> future = Bukkit.getScheduler().callSyncMethod(owningPlugin, () -> player.teleport(location));
            boolean success = future.get(1, TimeUnit.SECONDS);
            if(success) {
                sender.sendRichMessage("<gray>Teleported");
            }   else    {
                sender.sendRichMessage("<red>Teleportation failed");
            }
        });
    }

    @Executes
    @Permission("offlineplayer.gamemode")
    public void execSetGamemode(CommandSender sender, PlayerProfile playerProfile, @Literal String gamemode, @Literal({"survival", "creative", "adventure", "spectator"}) String gameModeName) {
        runCommand(sender, () -> {
            if(!canEdit(playerProfile)) {
                sender.sendRichMessage("<red>That player is not available");
                return;
            }

            GameMode gameMode = GameMode.valueOf(gameModeName.toUpperCase());

            api.write(playerProfile.getId(), nbt -> {
                api.setGameMode(nbt, gameMode);
            });
            sender.sendRichMessage("<gray>Successfully set gamemode to <green>" + gameMode.name());
        });
    }

    @Executes
    @Permission("offlineplayer.tphere")
    public void execTeleportHere(CommandSender sender, @Executor Player player, PlayerProfile playerProfile, @Literal String tphere) {
        runCommand(sender, () -> {
            if(!canEdit(playerProfile)) {
                sender.sendRichMessage("<red>That player is not available");
                return;
            }

            Location location = player.getLocation();

            api.write(playerProfile.getId(), nbt -> {
                api.setLocation(nbt, location);
            });
            sender.sendRichMessage("<gray>Teleported");
        });
    }

    @Executes
    @Permission("offlineplayer.sethealth")
    public void execSetHealth(CommandSender sender, @Executor Player player, PlayerProfile playerProfile, @Literal String sethealth, float value) {
        runCommand(sender, () -> {
            if(!canEdit(playerProfile)) {
                sender.sendRichMessage("<red>That player is not available");
                return;
            }

            api.write(playerProfile.getId(), nbt -> {
                api.setHealth(nbt, value);
            });
            sender.sendRichMessage("<gray>Health set");
        });
    }
    private boolean canView(PlayerProfile profile) {
        if(profile == null || profile.getId() == null) return false;
        return Bukkit.getOfflinePlayer(profile.getId()).hasPlayedBefore();
    }

    private boolean canEdit(PlayerProfile profile) {
        if(profile == null || profile.getId() == null) return false;
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(profile.getId());
        return !offlinePlayer.isOnline() && offlinePlayer.hasPlayedBefore();
    }

    private void runCommand(CommandSender sender, ThrowingRunnable runnable) {
        owningPlugin.getServer().getScheduler().runTaskAsynchronously(owningPlugin, () -> {
            try {
                runnable.run();
            } catch (Exception e) {
                sender.sendRichMessage("<red>An error occurred during command execution. Please check the server logs for more details.");
                log.error("Command execution failed: {}", e.getMessage(), e);
            }
        });
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private record Report(
            float health,
            GameMode gameMode,
            Location location
    ) {}

}

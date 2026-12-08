package pluginsfix.icelobby.listener;

import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import pluginsfix.icelobby.config.LobbyConfig;
import pluginsfix.icelobby.service.SpawnService;

public final class LobbyPlayerListener implements Listener {

    private final LobbyConfig config;
    private final SpawnService spawnService;

    public LobbyPlayerListener(LobbyConfig config, SpawnService spawnService) {
        this.config = config;
        this.spawnService = spawnService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (config.isHideJoinMessage()) {
            event.joinMessage(null);
        }
        if (config.isTeleportOnJoin()) {
            spawnService.teleportToSpawn(player);
        }
        if (!player.hasPermission("icelobby.admin")) {
            player.setGameMode(config.getJoinGameMode());
        }
        if (config.isClearInventoryOnJoin()) {
            player.getInventory().clear();
        }
        if (config.isHealOnJoin()) {
            AttributeInstance maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            player.setHealth(maxHealth != null ? maxHealth.getValue() : 20.0);
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
            player.setFireTicks(0);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (config.isHideQuitMessage()) {
            event.quitMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (config.isHideDeathMessage()) {
            event.deathMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!config.isTeleportOnRespawn()) {
            return;
        }
        Location spawn = spawnService.getSpawnLocation(event.getPlayer().getWorld());
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld()) || !config.isVoidTeleport()) {
            return;
        }
        if (event.getTo().getY() < config.getVoidYLevel()) {
            spawnService.teleportToSpawn(player);
        }
    }
}

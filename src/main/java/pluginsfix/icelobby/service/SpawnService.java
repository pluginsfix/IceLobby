package pluginsfix.icelobby.service;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icelobby.config.LobbyConfig;

public final class SpawnService {

    private final JavaPlugin plugin;
    private final LobbyConfig config;

    public SpawnService(JavaPlugin plugin, LobbyConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    public Location getSpawnLocation(World fallbackWorld) {
        if (config.isSpawnConfigured() && config.getSpawnWorld() != null) {
            World world = Bukkit.getWorld(config.getSpawnWorld());
            if (world != null) {
                return new Location(
                        world,
                        config.getSpawnX(),
                        config.getSpawnY(),
                        config.getSpawnZ(),
                        config.getSpawnYaw(),
                        config.getSpawnPitch()
                );
            }
        }
        if (fallbackWorld != null) {
            return fallbackWorld.getSpawnLocation();
        }
        if (!Bukkit.getWorlds().isEmpty()) {
            return Bukkit.getWorlds().get(0).getSpawnLocation();
        }
        return null;
    }

    public void teleportToSpawn(Player player) {
        Location target = getSpawnLocation(player.getWorld());
        if (target != null) {
            player.teleportAsync(target);
        }
    }

    public void setSpawn(Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        plugin.getConfig().set("spawn.configured", true);
        plugin.getConfig().set("spawn.world", location.getWorld().getName());
        plugin.getConfig().set("spawn.x", location.getX());
        plugin.getConfig().set("spawn.y", location.getY());
        plugin.getConfig().set("spawn.z", location.getZ());
        plugin.getConfig().set("spawn.yaw", location.getYaw());
        plugin.getConfig().set("spawn.pitch", location.getPitch());
        plugin.saveConfig();
        config.reload(plugin.getConfig());
    }
}

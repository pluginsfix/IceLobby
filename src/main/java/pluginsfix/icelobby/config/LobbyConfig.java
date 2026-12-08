package pluginsfix.icelobby.config;

import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class LobbyConfig {

    private volatile boolean spawnConfigured;
    private volatile String spawnWorld;
    private volatile double spawnX;
    private volatile double spawnY;
    private volatile double spawnZ;
    private volatile float spawnYaw;
    private volatile float spawnPitch;

    private volatile boolean blockBreak;
    private volatile boolean blockPlace;
    private volatile boolean trampleFarmland;
    private volatile boolean blockChat;
    private volatile boolean blockPvp;
    private volatile boolean blockDamage;
    private volatile boolean blockDrop;
    private volatile boolean blockPickup;
    private volatile boolean blockInteract;
    private volatile boolean blockHunger;
    private volatile boolean blockMobSpawn;
    private volatile boolean blockWeather;
    private volatile boolean blockExplosions;
    private volatile boolean blockFireSpread;
    private volatile boolean blockLeafDecay;

    private volatile boolean teleportOnJoin;
    private volatile boolean teleportOnRespawn;
    private volatile boolean voidTeleport;
    private volatile double voidYLevel;
    private volatile GameMode joinGameMode;
    private volatile boolean clearInventoryOnJoin;
    private volatile boolean healOnJoin;
    private volatile boolean hideJoinMessage;
    private volatile boolean hideQuitMessage;
    private volatile boolean hideDeathMessage;

    private volatile boolean lockTime;
    private volatile long lockedTime;
    private volatile Set<String> enabledWorlds;

    public void reload(FileConfiguration config) {
        this.spawnConfigured = config.getBoolean("spawn.configured");
        this.spawnWorld = config.getString("spawn.world");
        this.spawnX = config.getDouble("spawn.x");
        this.spawnY = config.getDouble("spawn.y");
        this.spawnZ = config.getDouble("spawn.z");
        this.spawnYaw = (float) config.getDouble("spawn.yaw");
        this.spawnPitch = (float) config.getDouble("spawn.pitch");

        this.blockBreak = config.getBoolean("protection.block-break");
        this.blockPlace = config.getBoolean("protection.block-place");
        this.trampleFarmland = config.getBoolean("protection.trample-farmland");
        this.blockChat = config.getBoolean("protection.block-chat");
        this.blockPvp = config.getBoolean("protection.block-pvp");
        this.blockDamage = config.getBoolean("protection.block-damage");
        this.blockDrop = config.getBoolean("protection.block-drop");
        this.blockPickup = config.getBoolean("protection.block-pickup");
        this.blockInteract = config.getBoolean("protection.block-interact");
        this.blockHunger = config.getBoolean("protection.block-hunger");
        this.blockMobSpawn = config.getBoolean("protection.block-mob-spawn");
        this.blockWeather = config.getBoolean("protection.block-weather");
        this.blockExplosions = config.getBoolean("protection.block-explosions");
        this.blockFireSpread = config.getBoolean("protection.block-fire-spread");
        this.blockLeafDecay = config.getBoolean("protection.block-leaf-decay");

        this.teleportOnJoin = config.getBoolean("player.teleport-on-join");
        this.teleportOnRespawn = config.getBoolean("player.teleport-on-respawn");
        this.voidTeleport = config.getBoolean("player.void-teleport");
        this.voidYLevel = config.getDouble("player.void-y-level");
        this.joinGameMode = parseGameMode(config.getString("player.gamemode"));
        this.clearInventoryOnJoin = config.getBoolean("player.clear-inventory-on-join");
        this.healOnJoin = config.getBoolean("player.heal-on-join");
        this.hideJoinMessage = config.getBoolean("player.hide-join-message");
        this.hideQuitMessage = config.getBoolean("player.hide-quit-message");
        this.hideDeathMessage = config.getBoolean("player.hide-death-message");

        this.lockTime = config.getBoolean("world.lock-time");
        this.lockedTime = config.getLong("world.time");
        List<String> worlds = config.getStringList("world.enabled-worlds");
        Set<String> normalized = new HashSet<>();
        for (String world : worlds) {
            if (world != null && !world.isBlank()) {
                normalized.add(world.toLowerCase(Locale.ROOT));
            }
        }
        this.enabledWorlds = Set.copyOf(normalized);
    }

    private GameMode parseGameMode(String value) {
        if (value == null || value.isBlank()) {
            return GameMode.ADVENTURE;
        }
        try {
            return GameMode.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return GameMode.ADVENTURE;
        }
    }

    public boolean isLobbyWorld(World world) {
        if (world == null) {
            return false;
        }
        Set<String> worlds = this.enabledWorlds;
        return worlds.isEmpty() || worlds.contains(world.getName().toLowerCase(Locale.ROOT));
    }

    public boolean isSpawnConfigured() {
        return spawnConfigured;
    }

    public String getSpawnWorld() {
        return spawnWorld;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public double getSpawnZ() {
        return spawnZ;
    }

    public float getSpawnYaw() {
        return spawnYaw;
    }

    public float getSpawnPitch() {
        return spawnPitch;
    }

    public boolean isBlockBreak() {
        return blockBreak;
    }

    public boolean isBlockPlace() {
        return blockPlace;
    }

    public boolean isTrampleFarmland() {
        return trampleFarmland;
    }

    public boolean isBlockChat() {
        return blockChat;
    }

    public boolean isBlockPvp() {
        return blockPvp;
    }

    public boolean isBlockDamage() {
        return blockDamage;
    }

    public boolean isBlockDrop() {
        return blockDrop;
    }

    public boolean isBlockPickup() {
        return blockPickup;
    }

    public boolean isBlockInteract() {
        return blockInteract;
    }

    public boolean isBlockHunger() {
        return blockHunger;
    }

    public boolean isBlockMobSpawn() {
        return blockMobSpawn;
    }

    public boolean isBlockWeather() {
        return blockWeather;
    }

    public boolean isBlockExplosions() {
        return blockExplosions;
    }

    public boolean isBlockFireSpread() {
        return blockFireSpread;
    }

    public boolean isBlockLeafDecay() {
        return blockLeafDecay;
    }

    public boolean isTeleportOnJoin() {
        return teleportOnJoin;
    }

    public boolean isTeleportOnRespawn() {
        return teleportOnRespawn;
    }

    public boolean isVoidTeleport() {
        return voidTeleport;
    }

    public double getVoidYLevel() {
        return voidYLevel;
    }

    public GameMode getJoinGameMode() {
        return joinGameMode;
    }

    public boolean isClearInventoryOnJoin() {
        return clearInventoryOnJoin;
    }

    public boolean isHealOnJoin() {
        return healOnJoin;
    }

    public boolean isHideJoinMessage() {
        return hideJoinMessage;
    }

    public boolean isHideQuitMessage() {
        return hideQuitMessage;
    }

    public boolean isHideDeathMessage() {
        return hideDeathMessage;
    }

    public boolean isLockTime() {
        return lockTime;
    }

    public long getLockedTime() {
        return lockedTime;
    }
}

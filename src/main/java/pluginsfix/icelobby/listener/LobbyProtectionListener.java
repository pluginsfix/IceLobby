package pluginsfix.icelobby.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icelobby.config.LobbyConfig;
import pluginsfix.icelobby.config.MessageService;
import pluginsfix.icelobby.service.SpawnService;

public final class LobbyProtectionListener implements Listener {

    private final JavaPlugin plugin;
    private final LobbyConfig config;
    private final MessageService messages;
    private final SpawnService spawnService;

    public LobbyProtectionListener(
            JavaPlugin plugin,
            LobbyConfig config,
            MessageService messages,
            SpawnService spawnService
    ) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
        this.spawnService = spawnService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockBreak() && !hasBypass(player, "icelobby.bypass.build")) {
            event.setCancelled(true);
            messages.send(player, "build-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockPlace() && !hasBypass(player, "icelobby.bypass.build")) {
            event.setCancelled(true);
            messages.send(player, "build-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        if (event.getAction() == Action.PHYSICAL && block.getType() == Material.FARMLAND) {
            if (config.isTrampleFarmland()) {
                event.setCancelled(true);
            }
            return;
        }
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK
                && block.getType().isInteractable()
                && config.isBlockInteract()
                && !hasBypass(player, "icelobby.bypass.interact")) {
            event.setCancelled(true);
            messages.send(player, "interact-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityInteract(EntityInteractEvent event) {
        Block block = event.getBlock();
        if (!config.isLobbyWorld(block.getWorld())) {
            return;
        }
        if (block.getType() == Material.FARMLAND && config.isTrampleFarmland()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockChat() && !hasBypass(player, "icelobby.bypass.chat")) {
            event.setCancelled(true);
            messages.send(player, "chat-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        World world = event.getEntity().getWorld();
        if (!config.isLobbyWorld(world) || !config.isBlockPvp()) {
            return;
        }
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker != null && !hasBypass(attacker, "icelobby.bypass.pvp")) {
            event.setCancelled(true);
            messages.send(attacker, "pvp-blocked");
            return;
        }
        if (event.getEntity() instanceof Player victim && !hasBypass(victim, "icelobby.bypass.pvp")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID && config.isVoidTeleport()) {
            event.setCancelled(true);
            player.getScheduler().run(plugin, task -> spawnService.teleportToSpawn(player), null);
            return;
        }
        if (config.isBlockDamage() && !hasBypass(player, "icelobby.bypass.pvp")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockDrop() && !hasBypass(player, "icelobby.bypass.drop")) {
            event.setCancelled(true);
            messages.send(player, "drop-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockPickup() && !hasBypass(player, "icelobby.bypass.pickup")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockInteract() && !hasBypass(player, "icelobby.bypass.interact")) {
            event.setCancelled(true);
            messages.send(player, "interact-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockInteract() && !hasBypass(player, "icelobby.bypass.interact")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        Player player = event.getPlayer();
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockInteract() && !hasBypass(player, "icelobby.bypass.interact")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!config.isLobbyWorld(player.getWorld())) {
            return;
        }
        if (config.isBlockHunger()) {
            event.setCancelled(true);
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!config.isLobbyWorld(event.getLocation().getWorld()) || !config.isBlockMobSpawn()) {
            return;
        }
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (reason != CreatureSpawnEvent.SpawnReason.CUSTOM
                && reason != CreatureSpawnEvent.SpawnReason.COMMAND) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWeatherChange(WeatherChangeEvent event) {
        if (!config.isLobbyWorld(event.getWorld()) || !config.isBlockWeather()) {
            return;
        }
        if (event.toWeatherState()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onThunderChange(ThunderChangeEvent event) {
        if (!config.isLobbyWorld(event.getWorld()) || !config.isBlockWeather()) {
            return;
        }
        if (event.toThunderState()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!config.isLobbyWorld(event.getLocation().getWorld()) || !config.isBlockExplosions()) {
            return;
        }
        event.blockList().clear();
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!config.isLobbyWorld(event.getBlock().getWorld()) || !config.isBlockExplosions()) {
            return;
        }
        event.blockList().clear();
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBurn(BlockBurnEvent event) {
        if (config.isLobbyWorld(event.getBlock().getWorld()) && config.isBlockFireSpread()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockIgnite(BlockIgniteEvent event) {
        if (!config.isLobbyWorld(event.getBlock().getWorld()) || !config.isBlockFireSpread()) {
            return;
        }
        if (event.getPlayer() != null && hasBypass(event.getPlayer(), "icelobby.bypass.build")) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onLeavesDecay(LeavesDecayEvent event) {
        if (config.isLobbyWorld(event.getBlock().getWorld()) && config.isBlockLeafDecay()) {
            event.setCancelled(true);
        }
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private boolean hasBypass(Player player, String permission) {
        return player.hasPermission("icelobby.admin") || player.hasPermission(permission);
    }
}

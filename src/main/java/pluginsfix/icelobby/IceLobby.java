package pluginsfix.icelobby;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icelobby.command.IceLobbyCommand;
import pluginsfix.icelobby.command.SetSpawnCommand;
import pluginsfix.icelobby.command.SpawnCommand;
import pluginsfix.icelobby.config.LobbyConfig;
import pluginsfix.icelobby.config.MessageService;
import pluginsfix.icelobby.listener.LobbyPlayerListener;
import pluginsfix.icelobby.listener.LobbyProtectionListener;
import pluginsfix.icelobby.service.SpawnService;

import java.io.File;

public final class IceLobby extends JavaPlugin {

    private final LobbyConfig lobbyConfig = new LobbyConfig();
    private final MessageService messageService = new MessageService();
    private SpawnService spawnService;
    private ScheduledTask worldSyncTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveMessagesFile();

        reloadPluginConfig();
        this.spawnService = new SpawnService(this, lobbyConfig);

        getServer().getPluginManager().registerEvents(
                new LobbyProtectionListener(this, lobbyConfig, messageService, spawnService),
                this
        );
        getServer().getPluginManager().registerEvents(
                new LobbyPlayerListener(lobbyConfig, spawnService),
                this
        );

        registerCommands();
        startWorldSyncTask();
    }

    @Override
    public void onDisable() {
        if (worldSyncTask != null) {
            worldSyncTask.cancel();
            worldSyncTask = null;
        }
    }

    public void reloadPluginConfig() {
        reloadConfig();
        lobbyConfig.reload(getConfig());
        messageService.reload(new File(getDataFolder(), "messages.yml"));
    }

    private void saveMessagesFile() {
        File messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false);
        }
    }

    private void registerCommands() {
        PluginCommand spawnCmd = getCommand("spawn");
        if (spawnCmd != null) {
            spawnCmd.setExecutor(new SpawnCommand(spawnService, messageService));
        }
        PluginCommand setSpawnCmd = getCommand("setspawn");
        if (setSpawnCmd != null) {
            setSpawnCmd.setExecutor(new SetSpawnCommand(spawnService, messageService));
        }
        PluginCommand adminCmd = getCommand("icelobby");
        if (adminCmd != null) {
            IceLobbyCommand executor = new IceLobbyCommand(this, messageService);
            adminCmd.setExecutor(executor);
            adminCmd.setTabCompleter(executor);
        }
    }

    private void startWorldSyncTask() {
        this.worldSyncTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                this,
                task -> {
                    for (World world : Bukkit.getWorlds()) {
                        if (!lobbyConfig.isLobbyWorld(world)) {
                            continue;
                        }
                        if (lobbyConfig.isLockTime()) {
                            world.setTime(lobbyConfig.getLockedTime());
                        }
                        if (lobbyConfig.isBlockWeather() && (world.hasStorm() || world.isThundering())) {
                            world.setStorm(false);
                            world.setThundering(false);
                        }
                    }
                },
                20L,
                100L
        );
    }
}

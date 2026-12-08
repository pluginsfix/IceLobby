package pluginsfix.icelobby.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pluginsfix.icelobby.config.MessageService;
import pluginsfix.icelobby.service.SpawnService;

public final class SpawnCommand implements CommandExecutor {

    private final SpawnService spawnService;
    private final MessageService messages;

    public SpawnCommand(SpawnService spawnService, MessageService messages) {
        this.spawnService = spawnService;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "player-only");
            return true;
        }
        spawnService.teleportToSpawn(player);
        messages.send(player, "spawn-teleported");
        return true;
    }
}

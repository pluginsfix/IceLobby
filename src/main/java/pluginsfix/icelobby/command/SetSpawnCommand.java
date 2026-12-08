package pluginsfix.icelobby.command;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pluginsfix.icelobby.config.MessageService;
import pluginsfix.icelobby.service.SpawnService;

import java.util.Locale;
import java.util.Map;

public final class SetSpawnCommand implements CommandExecutor {

    private final SpawnService spawnService;
    private final MessageService messages;

    public SetSpawnCommand(SpawnService spawnService, MessageService messages) {
        this.spawnService = spawnService;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("icelobby.admin")) {
            messages.send(sender, "no-permission");
            return true;
        }
        if (!(sender instanceof Player player)) {
            messages.send(sender, "player-only");
            return true;
        }
        Location location = player.getLocation();
        spawnService.setSpawn(location);
        messages.send(player, "spawn-set", Map.of(
                "{world}", location.getWorld().getName(),
                "{x}", String.format(Locale.US, "%.2f", location.getX()),
                "{y}", String.format(Locale.US, "%.2f", location.getY()),
                "{z}", String.format(Locale.US, "%.2f", location.getZ())
        ));
        return true;
    }
}

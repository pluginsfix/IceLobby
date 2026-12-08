package pluginsfix.icelobby.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import pluginsfix.icelobby.IceLobby;
import pluginsfix.icelobby.config.MessageService;

import java.util.List;

public final class IceLobbyCommand implements CommandExecutor, TabCompleter {

    private final IceLobby plugin;
    private final MessageService messages;

    public IceLobbyCommand(IceLobby plugin, MessageService messages) {
        this.plugin = plugin;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("icelobby.admin")) {
            messages.send(sender, "no-permission");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfig();
            messages.send(sender, "reloaded");
            return true;
        }
        messages.send(sender, "usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("icelobby.admin")) {
            return List.of("reload");
        }
        return List.of();
    }
}

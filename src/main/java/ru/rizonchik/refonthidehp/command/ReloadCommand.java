package ru.rizonchik.refonthidehp.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import ru.rizonchik.refonthidehp.RefontHideHP;

public class ReloadCommand implements CommandExecutor {

    private final RefontHideHP plugin;

    public ReloadCommand(RefontHideHP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        plugin.reloadConfig();
        s.sendMessage(ChatColor.GREEN + "RefontHideHP reloaded.");
        return true;
    }
}
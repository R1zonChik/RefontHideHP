package ru.rizonchik.refonthidehp.command;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import ru.rizonchik.refonthidehp.RefontHideHP;

public class DebugCommand implements CommandExecutor {

    private final RefontHideHP plugin;

    public DebugCommand(RefontHideHP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!(s instanceof Player)) {
            s.sendMessage("Players only");
            return true;
        }
        Player p = (Player) s;
        AttributeInstance att = p.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        double real = plugin.getHealthManager().getRealHealth(p);
        double srv = p.getHealth();
        double max = att != null ? att.getBaseValue() : -1;
        boolean inv = p.hasPotionEffect(PotionEffectType.INVISIBILITY);
        double fake = plugin.getHealthManager().calculateFakeHP(real);

        p.sendMessage(ChatColor.GOLD + "Debug | Информация:");
        p.sendMessage(ChatColor.GRAY + "Реальное HP: " + ChatColor.GREEN + real);
        p.sendMessage(ChatColor.GRAY + "Серверное HP: " + ChatColor.GREEN + srv);
        p.sendMessage(ChatColor.GRAY + "Max Health: " + ChatColor.GREEN + max);
        p.sendMessage(ChatColor.GRAY + "Невидимость: " + ChatColor.GREEN + inv);
        p.sendMessage(ChatColor.GRAY + "Фейк HP для других: " + ChatColor.GREEN + fake);
        p.sendMessage(ChatColor.GRAY + "Фейк MaxHealth: " + ChatColor.GREEN + plugin.getHealthManager().getFakeMaxHealth());
        return true;
    }
}
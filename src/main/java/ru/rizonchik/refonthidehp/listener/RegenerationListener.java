package ru.rizonchik.refonthidehp.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import ru.rizonchik.refonthidehp.RefontHideHP;

public class RegenerationListener implements Listener {

    private final RefontHideHP plugin;

    public RegenerationListener(RefontHideHP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRegen(EntityRegainHealthEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        Player p = (Player) e.getEntity();
        double cur = plugin.getHealthManager().getRealHealth(p);
        double nxt = Math.min(20.0, cur + e.getAmount());
        plugin.getHealthManager().setRealHealth(p, nxt);
    }
}
package ru.rizonchik.refonthidehp.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import ru.rizonchik.refonthidehp.RefontHideHP;

public class DamageListener implements Listener {

    private final RefontHideHP plugin;

    public DamageListener(RefontHideHP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        Player p = (Player) e.getEntity();
        double cur = plugin.getHealthManager().getRealHealth(p);
        double nxt = Math.max(0, cur - e.getFinalDamage());
        plugin.getHealthManager().setRealHealth(p, nxt);
    }
}
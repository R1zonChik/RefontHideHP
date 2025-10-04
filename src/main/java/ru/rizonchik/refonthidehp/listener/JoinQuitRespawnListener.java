package ru.rizonchik.refonthidehp.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import ru.rizonchik.refonthidehp.RefontHideHP;

public class JoinQuitRespawnListener implements Listener {

    private final RefontHideHP plugin;

    public JoinQuitRespawnListener(RefontHideHP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getHealthManager().initializePlayer(p), 1L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.getHealthManager().removePlayer(e.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getHealthManager().setRealHealth(e.getPlayer(), 20.0), 2L);
    }
}
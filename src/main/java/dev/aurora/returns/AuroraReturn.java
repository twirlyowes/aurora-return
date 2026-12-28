package dev.aurora.returns;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// /return       -> go back to where you last died.
// /return tp    -> go back to the spot you left before your last teleport (works with BetterTPA, /warp, etc.).
public final class AuroraReturn extends JavaPlugin implements Listener {

    private final Map<UUID, Location> lastDeath = new HashMap<>();
    private final Map<UUID, Location> lastTeleportFrom = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        CommandExecutor executor = (sender, command, label, args) -> handle(sender, args);
        if (getCommand("return") != null) {
            getCommand("return").setExecutor(executor);
        }
        getLogger().info("AuroraReturn enabled.");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        lastDeath.put(event.getEntity().getUniqueId(), event.getEntity().getLocation().clone());
    }

    // Records the spot a player left on every teleport. Ignores teleports that land in the same spot.
    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from == null || to == null || from.getWorld() == null) return;
        if (from.getWorld().equals(to.getWorld()) && from.distanceSquared(to) < 0.01) return;
        lastTeleportFrom.put(event.getPlayer().getUniqueId(), from.clone());
    }

    private boolean handle(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use /return.");
            return true;
        }
        boolean useTeleport = args.length > 0 && args[0].equalsIgnoreCase("tp");
        Location target = useTeleport
                ? lastTeleportFrom.get(player.getUniqueId())
                : lastDeath.get(player.getUniqueId());
        if (target == null) {
            player.sendMessage(useTeleport
                    ? "No previous teleport spot to return to yet."
                    : "No death spot to return to yet.");
            return true;
        }
        player.teleport(target);
        player.sendMessage(useTeleport
                ? "Returned to the spot before your last teleport."
                : "Returned to your last death spot.");
        return true;
    }
}

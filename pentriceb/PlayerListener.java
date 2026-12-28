/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Sound
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.util.Vector
 */
package pentriceb;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import pentriceb.ButtService;
import pentriceb.Main;

public final class PlayerListener
implements Listener {
    private final Main plugin;
    private final ButtService service;
    private final Map<UUID, Long> cooldownUntil = new HashMap<UUID, Long>();

    public PlayerListener(Main main) {
        this.plugin = main;
        this.service = main.getButtService();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        this.cooldownUntil.remove(playerQuitEvent.getPlayer().getUniqueId());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        final Player player = playerJoinEvent.getPlayer();
        this.service.ensure(player);
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, new Runnable(){
            final /* synthetic */ PlayerListener this$0;
            {
                this.this$0 = playerListener;
            }

            @Override
            public void run() {
                this.this$0.service.ensure(player);
            }
        }, 1L);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent playerChangedWorldEvent) {
        final Player player = playerChangedWorldEvent.getPlayer();
        String string = playerChangedWorldEvent.getFrom().getName();
        String string2 = player.getWorld().getName();
        if (this.service.isEnabledWorld(string2)) {
            this.service.ensure(player);
            this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, new Runnable(){
                final /* synthetic */ PlayerListener this$0;
                {
                    this.this$0 = playerListener;
                }

                @Override
                public void run() {
                    this.this$0.service.ensure(player);
                }
            }, 1L);
        } else if (this.service.isEnabledWorld(string) && this.plugin.getConfig().getBoolean("remove-on-leave", true)) {
            this.service.remove(player);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent playerRespawnEvent) {
        final Player player = playerRespawnEvent.getPlayer();
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, new Runnable(){
            final /* synthetic */ PlayerListener this$0;
            {
                this.this$0 = playerListener;
            }

            @Override
            public void run() {
                this.this$0.service.ensure(player);
            }
        }, 2L);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent playerDeathEvent) {
        Iterator iterator = playerDeathEvent.getDrops().iterator();
        while (iterator.hasNext()) {
            if (!this.service.isButt((ItemStack)iterator.next())) continue;
            iterator.remove();
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent playerDropItemEvent) {
        if (this.service.isEnabledWorld(playerDropItemEvent.getPlayer()) && this.service.isButt(playerDropItemEvent.getItemDrop().getItemStack())) {
            playerDropItemEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPearlClick(PlayerInteractEvent playerInteractEvent) {
        double d;
        boolean bl;
        Action action = playerInteractEvent.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack itemStack = playerInteractEvent.getItem();
        if (!this.service.isButt(itemStack)) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        if (!this.service.isEnabledWorld(player)) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        long l = System.currentTimeMillis();
        UUID uUID = player.getUniqueId();
        Long l2 = this.cooldownUntil.get(uUID);
        if (l2 != null && l2 > l) {
            double d2 = (double)(l2 - l) / 1000.0;
            this.notifyCooldown(player, d2);
            return;
        }
        double d3 = fileConfiguration.getDouble("cooldown", 5.0);
        boolean bl2 = bl = d3 <= 0.0 || fileConfiguration.getBoolean("cooldown-bypass-permission", false) && player.hasPermission("pentriceb.cooldown.bypass");
        if (!bl) {
            this.cooldownUntil.put(uUID, l + (long)(d3 * 1000.0));
            if (fileConfiguration.getBoolean("cooldown-debug-log", true)) {
                this.plugin.getLogger().info(player.getName() + " used EnderButt (cooldown " + d3 + "s)");
            }
        }
        if (!((d = fileConfiguration.getDouble("multiplier", 2.0)) > 0.0)) {
            d = 2.0;
        }
        Vector vector = player.getLocation().getDirection().multiply(d);
        double d4 = fileConfiguration.getDouble("vertical-boost", 0.0);
        if (d4 > 0.0) {
            vector.setY(vector.getY() + d4);
        }
        player.setVelocity(vector);
        this.playSound(player);
    }

    private void notifyCooldown(Player player, double d) {
        String string;
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        String string2 = String.format(Locale.ENGLISH, "%.1f", d);
        if (string2.endsWith(".0")) {
            string2 = string2.substring(0, string2.length() - 2);
        }
        if ((string = fileConfiguration.getString("cooldown-message", "&cYou must wait &6%time% &cseconds before using the EnderButt again.")) == null) {
            string = "&cYou must wait &6%time% &cseconds before using the EnderButt again.";
        }
        String string3 = ChatColor.translateAlternateColorCodes((char)'&', (String)string.replace("%time%", string2));
        try {
            player.sendMessage(string3);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (fileConfiguration.getBoolean("cooldown-actionbar", true)) {
            this.sendActionBar(player, string3);
        }
        if (fileConfiguration.getBoolean("cooldown-sound", true)) {
            try {
                player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0f, 0.5f);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private void sendActionBar(Player player, String string) {
        try {
            Object object = player.getClass().getMethod("spigot", new Class[0]).invoke((Object)player, new Object[0]);
            Class<?> clazz = Class.forName("net.md_5.bungee.api.ChatMessageType");
            Class<?> clazz2 = Class.forName("net.md_5.bungee.api.chat.BaseComponent");
            Class<?> clazz3 = Class.forName("net.md_5.bungee.api.chat.TextComponent");
            Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), "ACTION_BAR");
            Object[] objectArray = (Object[])Array.newInstance(clazz2, 1);
            objectArray[0] = clazz3.getMethod("fromLegacyText", String.class).invoke(null, string);
            object.getClass().getMethod("sendMessage", clazz, objectArray.getClass()).invoke(object, enum_, objectArray);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void playSound(Player player) {
        Sound sound;
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        if (!fileConfiguration.getBoolean("shouldSound", true)) {
            return;
        }
        try {
            sound = Sound.valueOf((String)fileConfiguration.getString("sound", "ENDERMAN_TELEPORT").toUpperCase(Locale.ENGLISH));
        }
        catch (Throwable throwable) {
            sound = Sound.ENDERMAN_TELEPORT;
        }
        float f = this.readSoundValue(fileConfiguration, "pitchSound", 1.0f, 0.5f, 2.0f);
        float f2 = this.readSoundValue(fileConfiguration, "volumeSound", 1.0f, 0.0f, 100.0f);
        try {
            player.playSound(player.getLocation(), sound, f2, f);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private float readSoundValue(FileConfiguration fileConfiguration, String string, float f, float f2, float f3) {
        double d = fileConfiguration.getDouble(string, (double)f);
        if (d > 10.0) {
            d /= 100.0;
        }
        if (d < (double)f2) {
            d = f2;
        }
        if (d > (double)f3) {
            d = f3;
        }
        return (float)d;
    }
}


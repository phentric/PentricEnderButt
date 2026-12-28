/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package pentriceb;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pentriceb.ButtService;
import pentriceb.Main;

public final class InventoryListener
implements Listener {
    private final Main plugin;
    private final ButtService service;

    public InventoryListener(Main main) {
        this.plugin = main;
        this.service = main.getButtService();
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
        Inventory inventory;
        int n;
        if (!(inventoryClickEvent.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)inventoryClickEvent.getWhoClicked();
        if (!this.service.isEnabledWorld(player)) {
            return;
        }
        int n2 = this.service.getSlot();
        boolean bl = false;
        if (this.service.isButt(inventoryClickEvent.getCurrentItem()) || this.service.isButt(inventoryClickEvent.getCursor())) {
            bl = true;
        }
        if ((n = inventoryClickEvent.getHotbarButton()) >= 0 && (n == n2 || this.service.isButt(player.getInventory().getItem(n)))) {
            bl = true;
        }
        if ((inventory = inventoryClickEvent.getClickedInventory()) != null && inventory.equals((Object)player.getInventory()) && inventoryClickEvent.getSlot() == n2) {
            bl = true;
        }
        if (bl) {
            inventoryClickEvent.setCancelled(true);
            this.service.ensure(player);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onInventoryDrag(InventoryDragEvent inventoryDragEvent) {
        if (!(inventoryDragEvent.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)inventoryDragEvent.getWhoClicked();
        if (!this.service.isEnabledWorld(player)) {
            return;
        }
        if (this.service.isButt(inventoryDragEvent.getOldCursor()) || this.service.isButt(inventoryDragEvent.getCursor())) {
            inventoryDragEvent.setCancelled(true);
            this.service.ensure(player);
            return;
        }
        for (Integer n : inventoryDragEvent.getRawSlots()) {
            ItemStack itemStack = inventoryDragEvent.getView().getItem(n.intValue());
            if (!this.service.isButt(itemStack)) continue;
            inventoryDragEvent.setCancelled(true);
            this.service.ensure(player);
            return;
        }
        for (Integer n : inventoryDragEvent.getNewItems().values()) {
            if (!this.service.isButt((ItemStack)n)) continue;
            inventoryDragEvent.setCancelled(true);
            this.service.ensure(player);
            return;
        }
    }
}


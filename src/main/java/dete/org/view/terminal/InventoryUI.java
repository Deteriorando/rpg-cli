package dete.org.view.terminal;

import dete.org.core.entity.entities.Player;
import dete.org.core.inventory.Inventory;
import dete.org.core.inventory.Item;
import dete.org.core.inventory.ItemProperties;

import java.util.List;

import static dete.org.view.terminal.TerminalUI.print;
import static dete.org.view.terminal.TerminalUI.println;
import static dete.org.view.terminal.config.ConfigUI.TIMER_GENERAL;


public class InventoryUI {


    public static void inventoryScreen(Player player) {
        println("\n=== INVENTÁRIO ===");

        List<Inventory.InventorySlot> slots = player.getInventorySlots();
        if (slots.isEmpty()) {
            println("Seu inventário está vazio.");
            return;
        }

        for (int slotIndex = 0; slotIndex < slots.size(); slotIndex++) {
            Inventory.InventorySlot slot = slots.get(slotIndex);
            Item item = slot.getItem();

            String stack = item.hasProperty(ItemProperties.STACKABLE)
                    ? " (x" + slot.getQuantity() + "/" + item.getMaxStackSize() + ")"
                    : "";

            println((slotIndex + 1) + " - " + item.getName() + stack + " [" + item.getType().name() + "]");
        }
    }

    public static void askItemNumberMessage() {
        print("Número do item (0 para voltar): ");
    }

    public static void invalidItemMessage() {
        println("Esse item não existe!");
        TerminalUI.delay(TIMER_GENERAL);
    }

    public static void noItemsToUseMessage() {
        println("Você não tem itens para usar.");
        TerminalUI.delay(TIMER_GENERAL);
    }

    public static void itemUsedMessage(Item item) {
        println("🧪 Você usou " + item.getName() + "!");
        TerminalUI.delay(TIMER_GENERAL);
    }

    public static void noCanDropItemMessage() {
        println("Você não pode dropa o Item.");
    }
}

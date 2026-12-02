package dete.org.view.terminal.tui.panel;

import dete.org.core.inventory.Inventory.InventorySlot;
import dete.org.core.inventory.Item;
import dete.org.core.inventory.ItemProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Monta os textos dos botões do inventário.
 *
 * <p>É formatação pura: não desenha, não lê estado e não depende do painel
 * de decisão. Assim, o modo compacto e a tela de inventário usam os mesmos
 * rótulos.</p>
 */
public final class CombatItemLabels {

    private static final String BACK_LABEL = "[0] Voltar";

    private CombatItemLabels() {}

    /**
     * Monta um rótulo por pilha de itens e, no final, o botão Voltar.
     *
     * @param inventorySlots pilhas de itens da mochila
     * @return textos dos botões, na ordem em que aparecem
     */
    public static List<String> inventoryLabels(List<InventorySlot> inventorySlots) {
        List<String> buttonLabels = new ArrayList<>(inventorySlots.size() + 1);

        for (int slotIndex = 0; slotIndex < inventorySlots.size(); slotIndex++) {
            InventorySlot inventorySlot = inventorySlots.get(slotIndex);
            Item item = inventorySlot.getItem();
            buttonLabels.add("[" + (slotIndex + 1) + "] "
                    + item.getName() + stackQuantityText(inventorySlot));
        }

        buttonLabels.add(BACK_LABEL);
        return buttonLabels;
    }

    private static String stackQuantityText(InventorySlot inventorySlot) {
        Item item = inventorySlot.getItem();
        if (!item.hasProperty(ItemProperties.STACKABLE)) {
            return "";
        }
        return " (x" + inventorySlot.getQuantity() + "/" + item.getMaxStackSize() + ")";
    }
}

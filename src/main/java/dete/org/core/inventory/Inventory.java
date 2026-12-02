package dete.org.core.inventory;

import dete.org.core.inventory.exceptions.InventoryFullException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Organiza os itens do jogador em slots, juntando pilhas do mesmo item e
 * respeitando o limite de slots do inventário.
 *
 * <p>As regras de negócio estão descritas em
 * {@code Document/core/Inventory.md}.</p>
 */
public class Inventory {

    /** Um slot guarda um item e a quantidade que ele ocupa. */
    public static class InventorySlot {
        private final Item item;
        private int quantity;

        private InventorySlot(Item item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }

        public Item getItem() { return item; }
        public int getQuantity() { return quantity; }
    }

    private final int slotLimit;
    private final List<InventorySlot> slots = new ArrayList<>();

    /**
     * Cria um inventário vazio.
     *
     * @param slotLimit quantidade máxima de slots do inventário; pode ser zero,
     *                  mas não pode ser negativo
     * @throws IllegalArgumentException se o limite de slots for negativo
     */
    public Inventory(int slotLimit) {
        if (slotLimit < 0) {
            throw new IllegalArgumentException("O limite de slots não pode ser negativo.");
        }
        this.slotLimit = slotLimit;
    }

    /**
     * Adiciona o item ao inventário, completando as pilhas existentes do
     * mesmo item e abrindo novos slots para o que sobrar.
     *
     * <p>A adição é atômica: se a quantidade inteira não couber, nada é
     * alterado.</p>
     *
     * @param item     item a guardar (não pode ser nulo)
     * @param quantity quantidade a guardar (maior que zero)
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     * @throws InventoryFullException   se a quantidade não couber nos slots
     */
    public void addItem(Item item, int quantity) {
        if (!canAdd(item, quantity)) { // canAdd também valida os argumentos
            throw new InventoryFullException("O inventário está cheio! Não foi possível adicionar todos os itens.");
        }

        int remainingQuantity = fillExistingSlots(item, quantity);
        openNewSlots(item, remainingQuantity);
    }

    /**
     * Informa se a quantidade inteira do item cabe no inventário, sem
     * alterar nada.
     *
     * @param item     item a verificar (não pode ser nulo)
     * @param quantity quantidade a verificar (maior que zero)
     * @return {@code true} se a quantidade inteira couber nos slots
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     */
    public boolean canAdd(Item item, int quantity) {
        validateItem(item, quantity);

        long remainingQuantity = quantity;
        for (InventorySlot slot : slots) {
            if (isSameItem(slot, item)) {
                remainingQuantity -= spaceLeft(slot);
            }
        }

        long stackSize = stackLimit(item);
        long newSlotsNeeded = remainingQuantity <= 0 ? 0 : (remainingQuantity + stackSize - 1) / stackSize;
        return slots.size() + newSlotsNeeded <= slotLimit;
    }

    /**
     * Remove a quantidade pedida do item, consumindo primeiro os slots mais
     * recentes e apagando os que ficarem vazios.
     *
     * <p>A remoção é atômica: se o inventário não tiver a quantidade
     * inteira, nada é removido.</p>
     *
     * @param item     item a remover (não pode ser nulo)
     * @param quantity quantidade a remover (maior que zero)
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     * @throws IllegalStateException    se o inventário tiver menos do que a
     *                                  quantidade pedida
     */
    public void removeItem(Item item, int quantity) {
        validateItem(item, quantity);

        if (countOf(item) < quantity) {
            throw new IllegalStateException("Não há itens suficientes para remover.");
        }

        int remainingQuantity = quantity;

        for (int slotIndex = slots.size() - 1; slotIndex >= 0 && remainingQuantity > 0; slotIndex--) {
            InventorySlot slot = slots.get(slotIndex);
            if (!isSameItem(slot, item)) continue;

            int quantityToRemove = Math.min(remainingQuantity, slot.quantity);
            slot.quantity -= quantityToRemove;
            remainingQuantity -= quantityToRemove;

            if (slot.quantity == 0) {
                slots.remove(slotIndex);
            }
        }
    }

    /**
     * Conta quantas unidades do item o inventário tem, somando todos os
     * slots.
     *
     * @param item item a contar (não pode ser nulo)
     * @return total de unidades encontradas
     * @throws IllegalArgumentException se o item for nulo
     */
    public long countOf(Item item) {
        validateItem(item);

        long totalQuantity = 0;
        for (InventorySlot slot : slots) {
            if (isSameItem(slot, item)) {
                totalQuantity += slot.quantity;
            }
        }
        return totalQuantity;
    }

    /**
     * Informa se o inventário tem pelo menos a quantidade pedida do item.
     *
     * @param item     item a verificar (não pode ser nulo)
     * @param quantity quantidade mínima procurada (maior que zero)
     * @return {@code true} se o inventário tiver a quantidade pedida
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     */
    public boolean contains(Item item, int quantity) {
        validateItem(item, quantity);
        return countOf(item) >= quantity;
    }

    /**
     * Devolve uma visão somente leitura dos slots, para quem precisa apenas
     * consultar o inventário.
     *
     * @return lista de slots que não pode ser alterada por quem está fora
     */
    public List<InventorySlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    private void validateItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("O item não pode ser nulo.");
        }
    }

    private void validateItem(Item item, int quantity) {
        validateItem(item);
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }

    private int fillExistingSlots(Item item, int quantity) {
        int remainingQuantity = quantity;

        for (InventorySlot slot : slots) {
            if (remainingQuantity > 0 && isSameItem(slot, item)) {
                int quantityToAdd = Math.min(remainingQuantity, spaceLeft(slot));
                slot.quantity += quantityToAdd;
                remainingQuantity -= quantityToAdd;
            }
        }
        return remainingQuantity;
    }

    private void openNewSlots(Item item, int quantity) {
        int remainingQuantity = quantity;

        while (remainingQuantity > 0) {
            int stackQuantity = Math.min(remainingQuantity, stackLimit(item));
            slots.add(new InventorySlot(item, stackQuantity));
            remainingQuantity -= stackQuantity;
        }
    }

    private boolean isStackable(Item item) {
        return item.hasProperty(ItemProperties.STACKABLE);
    }

    private int stackLimit(Item item) {
        return isStackable(item) ? item.getMaxStackSize() : 1;
    }

    private int spaceLeft(InventorySlot slot) {
        return stackLimit(slot.item) - slot.quantity;
    }

    private boolean isSameItem(InventorySlot slot, Item item) {
        return slot.item.getId().equals(item.getId());
    }
}

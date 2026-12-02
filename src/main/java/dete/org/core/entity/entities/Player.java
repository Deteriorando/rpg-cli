package dete.org.core.entity.entities;

import dete.org.core.entity.ClassStats;
import dete.org.core.entity.Classes;
import dete.org.core.entity.Entity;
import dete.org.core.inventory.DropResult;
import dete.org.core.inventory.Inventory;
import dete.org.core.inventory.Item;
import dete.org.core.inventory.ItemProperties;

import java.util.List;
import java.util.Objects;

/**
 * Entidade do jogador. Além dos atributos da {@link Entity}, ela possui
 * um inventário de 8 slots e operações de alto nível para guardar, largar e
 * usar itens.
 *
 * <p>As regras do inventário estão em {@code Document/core/Inventory.md} e
 * as da entidade em {@code Document/core/EntitySystem.md}.</p>
 */
public class Player extends Entity {

    /** Quantidade de slots da mochila do jogador. */
    private static final int INVENTORY_SLOTS = 8;

    // Privado e final: ninguém de fora recebe o Inventory, só usa os métodos do Player.
    private final Inventory inventory = new Inventory(INVENTORY_SLOTS);

    /**
     * Cria o jogador com o nome padrão da classe Java.
     *
     * @param type classe do jogador (não pode ser nula)
     */
    public Player(Classes type) {
        this(type, null);
    }

    /**
     * Cria o jogador com os atributos da classe e o nome informado.
     *
     * @param type classe do jogador (não pode ser nula)
     * @param name nome do jogador; se for nulo, usa o nome da classe Java
     */
    public Player(Classes type, String name) {
        this(Objects.requireNonNull(type, "O tipo da Classe não pode estar vazio!").getPlayerStats(), type, name);
    }

    private Player(ClassStats stats, Classes type, String name) {
        super(stats.life(), stats.damage(), type, stats.multiplier(), name);
    }

    @Override
    public String toString() {
        return "- Atributos do Player -\n" + getLife() + getDamage() + getEntityClass() + getMultiplier();
    }

    /**
     * Troca a classe do jogador e passa a usar os atributos dela.
     *
     * @param type nova classe (não pode ser nula)
     * @throws NullPointerException se a classe for nula
     */
    public void changeClass(Classes type) {
        setEntityClass(type); // lança NullPointerException se for nula
        applyStats(type.getPlayerStats());
    }

    /**
     * Volta aos atributos da classe atual, limpando o efeito ativo e zerando
     * a recarga da regeneração. Usado no fim de cada combate.
     */
    public void resetToClassStats() {
        clearEffect();
        resetCooldowns();
        applyStats(getEntityClass().getPlayerStats());
    }

    private void applyStats(ClassStats stats) {
        setLife(stats.life());
        setDamage(stats.damage());
        setMultiplier(stats.multiplier());
    }

    /**
     * Tenta guardar uma unidade do item.
     *
     * @param item item a guardar
     * @return {@code true} se coube; {@code false} se a mochila estiver cheia
     */
    public boolean addItemToInventory(Item item) {
        return addItemToInventory(item, 1);
    }

    /**
     * Tenta guardar a quantidade inteira do item. Se não couber tudo, nada é
     * alterado.
     *
     * @param item     item a guardar
     * @param quantity quantidade a guardar (maior que zero)
     * @return {@code true} se tudo coube; {@code false} se não coube
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     */
    public boolean addItemToInventory(Item item, int quantity) {
        if (!inventory.canAdd(item, quantity)) {
            return false;
        }
        inventory.addItem(item, quantity);
        return true;
    }

    /**
     * Tenta largar o item. Depois de validar o item e a quantidade, a
     * proibição de largar é conferida antes da quantidade possuída.
     *
     * @param item     item a largar (não pode ser nulo)
     * @param quantity quantidade a largar (maior que zero)
     * @return {@link DropResult#SUCCESS}, {@link DropResult#NON_DROPPABLE}
     *         ou {@link DropResult#NOT_ENOUGH_ITEMS}
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     */
    public DropResult dropItem(Item item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("O item não pode ser nulo.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (item.hasProperty(ItemProperties.NON_DROPPABLE)) {
            return DropResult.NON_DROPPABLE;
        }
        if (!inventory.contains(item, quantity)) {
            return DropResult.NOT_ENOUGH_ITEMS;
        }
        inventory.removeItem(item, quantity);
        return DropResult.SUCCESS;
    }

    /**
     * Usa o item. Itens {@code CONSUMABLE} perdem uma unidade depois do uso.
     *
     * @param item item a usar (não pode ser nulo)
     * @return {@code true} se o jogador tinha o item e ele foi usado
     * @throws IllegalArgumentException se o item for nulo
     */
    public boolean useItem(Item item) {
        if (!inventory.contains(item, 1)) {
            return false;
        }
        item.use(this);
        if (item.hasProperty(ItemProperties.CONSUMABLE)) {
            inventory.removeItem(item, 1);
        }
        return true;
    }

    /**
     * Informa se o jogador possui pelo menos a quantidade pedida do item.
     *
     * @param item     item a consultar (não pode ser nulo)
     * @param quantity quantidade mínima (maior que zero)
     * @return {@code true} se o jogador tiver a quantidade
     * @throws IllegalArgumentException se o item for nulo ou a quantidade
     *                                  não for maior que zero
     */
    public boolean hasItem(Item item, int quantity) {
        return inventory.contains(item, quantity);
    }

    /**
     * Devolve uma visão somente leitura dos slots, para o menu numerar e
     * escolher itens.
     *
     * @return slots do inventário
     */
    public List<Inventory.InventorySlot> getInventorySlots() {
        return inventory.getSlots();
    }
}

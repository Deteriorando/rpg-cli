package dete.org.core.inventory;

import dete.org.core.entity.Entity;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Base abstrata de todo item do jogo.
 *
 * <p>Guarda a identidade do item, o tipo, as propriedades e o limite de
 * pilha. Cada item concreto implementa {@link #use(Entity)} com o próprio
 * efeito. As regras estão em {@code Document/core/Items.md}.</p>
 */
public abstract class Item {
    private final String id;
    private final String name;
    private final String description;
    private final ItemType type;
    private final Set<ItemProperties> properties;
    private final int maxStackSize;

    /**
     * Cria um item com os dados fixos e as propriedades informadas.
     *
     * @param id           identificador do item; é guardado em maiúsculas
     * @param name         nome mostrado ao jogador
     * @param description  descrição mostrada ao jogador
     * @param type         categoria do item
     * @param maxStackSize limite de unidades por slot
     * @param property     propriedades do item
     * @throws NullPointerException     se id, nome, descrição, tipo, lista de
     *                                  propriedades ou uma propriedade for nula
     * @throws IllegalArgumentException se as propriedades ou o limite de pilha
     *                                  forem inválidos
     */
    public Item(String id, String name, String description, ItemType type, int maxStackSize, ItemProperties... property) {
        this.id = Objects.requireNonNull(id, "O id não pode ser nulo.").toUpperCase(Locale.ROOT);
        this.name = Objects.requireNonNull(name, "O nome não pode ser nulo.");
        this.description = Objects.requireNonNull(description, "A descrição não pode ser nula.");
        this.type = Objects.requireNonNull(type, "O tipo não pode ser nulo.");
        this.properties = EnumSet.noneOf(ItemProperties.class);

        Objects.requireNonNull(property, "Não pode haver propriedades nulas!");
        for (ItemProperties itemProperty : property) {
            this.properties.add(Objects.requireNonNull(itemProperty, "A propriedade não pode ser nula."));
        }

        validateProperties();
        validateMaxStackSize(maxStackSize);

        this.maxStackSize = maxStackSize;
    }

    /**
     * Informa se o item possui a propriedade pedida.
     *
     * @param property propriedade a consultar
     * @return {@code true} se a propriedade estiver presente
     */
    public boolean hasProperty(ItemProperties property) {
        return this.properties.contains(property);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ItemType getType() { return type; }


    public Set<ItemProperties> getProperties() {
        return Collections.unmodifiableSet(properties);
    }
    public int getMaxStackSize() { return maxStackSize; }

    public abstract void use(Entity user);

    @Override
    public String toString() {
        return "id: " + id
                + ", name: " + name
                + ", description: " + description
                + ", type: " + type;
    }

    private void validateProperties() {
        if (hasMoreThanOneExclusiveProperty()) {
            throw new IllegalArgumentException("Um item pode ter no máximo uma das propriedades "
                    + ItemProperties.CONSUMABLE + ", "
                    + ItemProperties.EQUIPPABLE + " e "
                    + ItemProperties.KEY_ITEM + ".");
        }

        if (hasProperty(ItemProperties.NON_DROPPABLE) && hasProperty(ItemProperties.TRADABLE)) {
            throw new IllegalArgumentException("A propriedade "
                    + ItemProperties.NON_DROPPABLE + " não pode estar junta com a "
                    + ItemProperties.TRADABLE + ".");
        }
    }

    private boolean hasMoreThanOneExclusiveProperty() {
        int exclusivePropertyCount = 0;
        if (hasProperty(ItemProperties.CONSUMABLE)) {
            exclusivePropertyCount++;
        }
        if (hasProperty(ItemProperties.EQUIPPABLE)) {
            exclusivePropertyCount++;
        }
        if (hasProperty(ItemProperties.KEY_ITEM)) {
            exclusivePropertyCount++;
        }
        return exclusivePropertyCount > 1;
    }

    private void validateMaxStackSize(int maxStackSize) {
        if (hasProperty(ItemProperties.STACKABLE) && maxStackSize < 1) {
            throw new IllegalArgumentException("Um item empilhável não pode ter o limite menor que 1.");
        }
        if (maxStackSize < 0) {
            throw new IllegalArgumentException("O limite de pilha não pode ser negativo.");
        }
    }
}
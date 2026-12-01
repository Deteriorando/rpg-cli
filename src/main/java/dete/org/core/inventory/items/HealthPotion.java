package dete.org.core.inventory.items;

import dete.org.core.entity.Entity;
import dete.org.core.inventory.Item;
import dete.org.core.inventory.ItemProperties;
import dete.org.core.inventory.ItemType;

/** Poção que devolve vida a quem a usa. */
public class HealthPotion extends Item {

    private static final int MAX_POTIONS_PER_SLOT = 10;

    private final double healAmount;

    /**
     * Cria uma poção de vida.
     *
     * @param healAmount quantidade de vida recuperada
     */
    public HealthPotion(double healAmount) {
        super("HEALTH_POTION",
                "Poção de Vida",
                "Recupera " + healAmount + " de vida.",
                ItemType.POTION,
                MAX_POTIONS_PER_SLOT,
                ItemProperties.STACKABLE, ItemProperties.CONSUMABLE);
        this.healAmount = healAmount;
    }

    /**
     * Regenera a vida do usuário.
     *
     * @param user entidade que usa a poção
     */
    @Override
    public void use(Entity user) {
        user.regeneration(healAmount);
    }
}

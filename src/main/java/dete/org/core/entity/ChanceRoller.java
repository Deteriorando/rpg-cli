package dete.org.core.entity;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Sorteia uma chance em porcentagem.
 *
 * <p>A entidade recebe uma instância de fora, então um teste pode entregar
 * um sorteio controlado em vez de depender da aleatoriedade.</p>
 */
public class ChanceRoller {

    /**
     * Sorteia se a chance informada aconteceu.
     *
     * @param chancePercent chance em porcentagem, de 0 a 100
     * @return {@code true} se o sorteio cair dentro da chance
     * @throws IllegalArgumentException se a chance estiver fora de 0 a 100
     */
    public boolean roll(int chancePercent) {
        if (chancePercent < 0 || chancePercent > 100) {
            throw new IllegalArgumentException("A chance deve estar entre 0 e 100.");
        }

        return ThreadLocalRandom.current().nextInt(100) < chancePercent;
    }
}

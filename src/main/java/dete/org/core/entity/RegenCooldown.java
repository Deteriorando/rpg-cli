package dete.org.core.entity;

/**
 * Controla o tempo de recarga da regeneração de uma entidade, em turnos.
 *
 * <p>A regeneração começa disponível, fica bloqueada depois de usada e volta
 * ao ficar disponível quando o contador chega a zero.</p>
 */
public class RegenCooldown {

    private static final int REGEN_COOLDOWN_TURNS = 4;

    private int turnsLeft = 0;

    /**
     * Informa se a regeneração pode ser usada agora.
     *
     * @return {@code true} se a regeneração estiver disponível
     */
    public boolean isAvailable() {
        return turnsLeft <= 0;
    }

    /**
     * Devolve quantos turnos faltam para a regeneração voltar.
     *
     * @return turnos restantes, nunca negativo
     */
    public int getTurnsLeft() {
        return turnsLeft;
    }

    /** Bloqueia a regeneração pela quantidade padrão de turnos. */
    public void trigger() {
        turnsLeft = REGEN_COOLDOWN_TURNS;
    }

    /** Avança um turno, sem deixar o contador ficar negativo. */
    public void update() {
        if (turnsLeft > 0) {
            turnsLeft--;
        }
    }

    /** Devolve a regeneração imediatamente. */
    public void reset() {
        turnsLeft = 0;
    }
}

package dete.org.view.terminal.tui.controller;

import dete.org.view.terminal.tui.terminal.TerminalSession;

/**
 * Pausas de apresentação da TUI de combate.
 *
 * <p>As pausas só acontecem em terminal interativo; em pipe ou redirecionamento
 * elas são ignoradas. Os tempos ficam aqui, com nome, em vez de números
 * soltos espalhados pelo controlador.</p>
 */
public final class CombatTiming {

    /** Pausa antes do turno do inimigo. */
    public static final long ENEMY_TURN_PAUSE_MILLISECONDS = 320;

    /** Pausa depois de um ataque. */
    public static final long ATTACK_PAUSE_MILLISECONDS = 240;

    /** Pausa depois de uma defesa. */
    public static final long DEFENSE_PAUSE_MILLISECONDS = 220;

    /** Pausa depois de uma regeneração. */
    public static final long REGENERATION_PAUSE_MILLISECONDS = 240;

    /** Pausa depois de uma ação inválida. */
    public static final long INVALID_ACTION_PAUSE_MILLISECONDS = 220;

    private final TerminalSession terminal;

    /**
     * Cria o controlador de pausas.
     *
     * @param terminal sessão usada para saber se há TTY
     */
    public CombatTiming(TerminalSession terminal) {
        this.terminal = terminal;
    }

    /**
     * Espera o tempo pedido quando há terminal interativo.
     *
     * @param milliseconds tempo de espera em milissegundos
     */
    public void pause(long milliseconds) {
        if (!terminal.isInteractiveTty()) {
            return;
        }
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}

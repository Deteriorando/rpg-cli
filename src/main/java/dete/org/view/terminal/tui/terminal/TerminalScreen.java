package dete.org.view.terminal.tui.terminal;

import dete.org.view.terminal.tui.style.AnsiStyle;

/**
 * Controla a tela alternativa do terminal.
 *
 * <p>A tela alternativa é uma segunda tela do terminal, usada para a TUI não
 * se misturar com o histórico de comandos. Ao sair, a tela anterior volta
 * como estava.</p>
 */
final class TerminalScreen {

    /** Entra na tela alternativa, esconde o cursor e limpa a tela. */
    private static final String ENTER_SEQUENCE = "\033[?1049h\033[?25l\033[2J\033[H";

    /** Restaura o cursor e a tela anterior. */
    private static final String EXIT_SEQUENCE = AnsiStyle.RESET + "\033[?25h\033[?1049l";

    private boolean active;

    /**
     * Informa se a tela alternativa está ativa.
     *
     * @return {@code true} quando a TUI está desenhando na tela alternativa
     */
    boolean isActive() {
        return active;
    }

    /** Entra na tela alternativa. */
    void enter() {
        System.out.print(ENTER_SEQUENCE);
        System.out.flush();
        active = true;
    }

    /** Sai da tela alternativa, se ela estiver ativa. */
    void exit() {
        if (!active) {
            return;
        }
        System.out.print(EXIT_SEQUENCE);
        System.out.flush();
        active = false;
    }

    /**
     * Desenha um quadro na posição inicial da tela.
     *
     * @param frameText texto do quadro
     */
    void paint(String frameText) {
        if (active) {
            System.out.print("\033[H" + frameText + "\033[J");
            System.out.flush();
            return;
        }
        System.out.println(frameText);
        System.out.flush();
    }

    /**
     * Limpa a tela e desenha um quadro.
     *
     * @param frameText texto do quadro
     */
    void clearAndPaint(String frameText) {
        if (active) {
            System.out.print("\033[2J\033[H" + frameText);
            System.out.flush();
            return;
        }
        paint(frameText);
    }
}

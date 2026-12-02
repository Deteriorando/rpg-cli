package dete.org.view.terminal.tui.input;

import dete.org.view.terminal.tui.terminal.TerminalSession.KeyEvent;

/**
 * Traduz teclas em comandos semânticos da TUI de combate.
 *
 * <p>A classe é pura: não lê o terminal, não altera estado e não desenha.
 * Isso permite testar o mapeamento sem um terminal de verdade.</p>
 */
public final class CombatKeyBindings {

    /**
     * Traduz uma tecla para o comando correspondente.
     *
     * @param key tecla lida do terminal
     * @return comando semântico da tecla
     */
    public CombatKeyCommand resolve(KeyEvent key) {
        return switch (key.type()) {
            case LEFT, UP -> CombatKeyCommand.of(CombatCommand.MOVE_PREVIOUS);
            case RIGHT, DOWN, TAB -> CombatKeyCommand.of(CombatCommand.MOVE_NEXT);
            case DIGIT -> CombatKeyCommand.select(key.digit());
            case ENTER -> CombatKeyCommand.of(CombatCommand.CONFIRM);
            case ESCAPE, BACKSPACE -> CombatKeyCommand.of(CombatCommand.CANCEL);
            case EOF -> CombatKeyCommand.of(CombatCommand.END_OF_INPUT);
            case CHAR -> resolveCharacter(key.character());
        };
    }

    /**
     * Traduz uma tecla na tela de fim de combate, em que a barra de espaço
     * também confirma.
     *
     * @param key tecla lida do terminal
     * @return comando semântico da tecla
     */
    public CombatKeyCommand resolveExit(KeyEvent key) {
        return switch (key.type()) {
            case ENTER -> CombatKeyCommand.of(CombatCommand.CONFIRM);
            case ESCAPE -> CombatKeyCommand.of(CombatCommand.CANCEL);
            case EOF -> CombatKeyCommand.of(CombatCommand.END_OF_INPUT);
            case CHAR -> resolveExitCharacter(key.character());
            default -> CombatKeyCommand.of(CombatCommand.IGNORE);
        };
    }

    private CombatKeyCommand resolveExitCharacter(char character) {
        if (character == ' ') {
            return CombatKeyCommand.of(CombatCommand.CONFIRM);
        }
        if (Character.toLowerCase(character) == 'q') {
            return CombatKeyCommand.of(CombatCommand.CANCEL);
        }
        return CombatKeyCommand.of(CombatCommand.IGNORE);
    }

    private CombatKeyCommand resolveCharacter(char character) {
        return switch (Character.toLowerCase(character)) {
            case 'a', 'h' -> CombatKeyCommand.of(CombatCommand.MOVE_PREVIOUS);
            case 'd', 'l' -> CombatKeyCommand.of(CombatCommand.MOVE_NEXT);
            case 'q' -> CombatKeyCommand.of(CombatCommand.CANCEL);
            default -> CombatKeyCommand.of(CombatCommand.IGNORE);
        };
    }
}

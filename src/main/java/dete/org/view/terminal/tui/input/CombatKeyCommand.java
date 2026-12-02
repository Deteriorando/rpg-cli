package dete.org.view.terminal.tui.input;

/**
 * Comando já traduzido de uma tecla, com o dígito quando houver.
 *
 * @param command comando semântico
 * @param digit   dígito digitado, ou {@code -1} quando o comando não é
 *                {@link CombatCommand#SELECT}
 */
public record CombatKeyCommand(CombatCommand command, int digit) {

    /** Dígito ausente. */
    public static final int NO_DIGIT = -1;

    /**
     * Cria um comando sem dígito.
     *
     * @param command comando semântico
     * @return comando com {@link #NO_DIGIT}
     */
    public static CombatKeyCommand of(CombatCommand command) {
        return new CombatKeyCommand(command, NO_DIGIT);
    }

    /**
     * Cria um comando de seleção por dígito.
     *
     * @param digit dígito digitado
     * @return comando {@link CombatCommand#SELECT}
     */
    public static CombatKeyCommand select(int digit) {
        return new CombatKeyCommand(CombatCommand.SELECT, digit);
    }
}

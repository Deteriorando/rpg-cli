package dete.org.view.terminal.tui.input;

/**
 * Comandos de entrada da TUI de combate.
 *
 * <p>Cada tecla é traduzida para um comando semântico antes de ser
 * executada. Assim, a leitura de teclas não conhece regras de seleção nem
 * de apresentação.</p>
 */
public enum CombatCommand {

    /** Move a seleção para a opção anterior. */
    MOVE_PREVIOUS,

    /** Move a seleção para a próxima opção. */
    MOVE_NEXT,

    /** Escolhe diretamente uma opção pelo número digitado. */
    SELECT,

    /** Confirma a opção selecionada. */
    CONFIRM,

    /** Cancela e volta, quando o contexto permite. */
    CANCEL,

    /** A entrada terminou (EOF ou Ctrl+D). */
    END_OF_INPUT,

    /** Tecla sem significado no contexto atual. */
    IGNORE
}

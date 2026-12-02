package dete.org.view.terminal.tui.terminal;

/**
 * Liga e desliga o modo raw do terminal.
 *
 * <p>Guarda o estado original do {@code stty} e o restaura ao sair. O modo raw
 * faz cada tecla chegar na hora, sem esperar Enter, e evita que o terminal
 * ecoe o que foi digitado.</p>
 */
final class RawTerminalMode {

    /** Configuração usada enquanto a TUI está aberta. */
    private static final String[] RAW_ARGUMENTS = {"-icanon", "-echo", "-ixon", "min", "1", "time", "0"};

    private String savedSttyState;
    private boolean active;

    /**
     * Informa se o modo raw está ligado.
     *
     * @return {@code true} quando as teclas chegam sem buffer de linha
     */
    boolean isActive() {
        return active;
    }

    /**
     * Liga o modo raw, guardando a configuração anterior.
     *
     * @return {@code true} se o modo raw foi ligado
     */
    boolean enter() {
        if (active) {
            return true;
        }

        String currentState = SttyCommand.run("-g");
        if (currentState == null || currentState.isEmpty()) {
            return false;
        }
        savedSttyState = currentState;

        if (SttyCommand.run(RAW_ARGUMENTS) == null) {
            return false;
        }

        active = true;
        return true;
    }

    /** Restaura a configuração original, se o modo raw estiver ligado. */
    void restore() {
        if (!active || savedSttyState == null || savedSttyState.isEmpty()) {
            return;
        }

        boolean interrupted = Thread.interrupted();
        try {
            SttyCommand.run(savedSttyState);
            active = false;
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

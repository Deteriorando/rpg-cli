package dete.org.view.terminal.tui.terminal;

/**
 * Descobre o tamanho atual do terminal.
 *
 * <p>Em modo raw, pergunta ao {@code stty}. Quando isso não é possível, usa
 * as variáveis de ambiente {@code COLUMNS} e {@code LINES} e, por fim, um
 * tamanho padrão.</p>
 */
final class TerminalSizeReader {

    /** Largura usada quando o terminal não informa o tamanho. */
    private static final int DEFAULT_COLUMNS = 116;

    /** Altura usada quando o terminal não informa o tamanho. */
    private static final int DEFAULT_ROWS = 34;

    /**
     * Consulta o tamanho do terminal.
     *
     * @param rawModeActive se o modo raw está ligado
     * @return tamanho atual
     */
    TerminalSession.Size query(boolean rawModeActive) {
        if (rawModeActive) {
            TerminalSession.Size sizeFromStty = queryWithStty();
            if (sizeFromStty != null) {
                return sizeFromStty;
            }
        }

        int columns = parseEnvironmentInt("COLUMNS", DEFAULT_COLUMNS);
        int rows = parseEnvironmentInt("LINES", DEFAULT_ROWS);
        return new TerminalSession.Size(columns, rows);
    }

    private TerminalSession.Size queryWithStty() {
        String output = SttyCommand.run("size");
        if (output == null || output.isEmpty()) {
            return null;
        }

        String[] parts = output.trim().split("\\s+");
        if (parts.length != 2) {
            return null;
        }

        try {
            int rows = Integer.parseInt(parts[0]);
            int columns = Integer.parseInt(parts[1]);
            if (columns > 0 && rows > 0) {
                return new TerminalSession.Size(columns, rows);
            }
        } catch (NumberFormatException numberFormatException) {
            // Cai para as variáveis de ambiente.
        }
        return null;
    }

    private static int parseEnvironmentInt(String name, int fallback) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            return fallback;
        }

        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException numberFormatException) {
            return fallback;
        }
    }
}

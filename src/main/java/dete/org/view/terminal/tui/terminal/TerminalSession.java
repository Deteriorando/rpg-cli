package dete.org.view.terminal.tui.terminal;

/**
 * Sessão de terminal usada pela TUI de combate.
 *
 * <p>A sessão só coordena as partes: modo raw ({@link RawTerminalMode}), tela
 * alternativa ({@link TerminalScreen}), tamanho ({@link TerminalSizeReader})
 * e leitura de teclas ({@link TerminalKeyPoller}).</p>
 */
public final class TerminalSession implements AutoCloseable {

    /** Tipos de tecla reconhecidos pela TUI. */
    public enum KeyType {
        LEFT, RIGHT, UP, DOWN, TAB,
        ENTER, ESCAPE, BACKSPACE,
        DIGIT, CHAR, EOF
    }

    /**
     * Uma tecla lida do terminal.
     *
     * @param type      tipo da tecla
     * @param character caractere, quando a tecla é {@link KeyType#CHAR}
     * @param digit     dígito, quando a tecla é {@link KeyType#DIGIT}
     */
    public record KeyEvent(KeyType type, char character, int digit) {

        /**
         * Cria uma tecla sem caractere nem dígito.
         *
         * @param type tipo da tecla
         * @return tecla criada
         */
        public static KeyEvent of(KeyType type) {
            return new KeyEvent(type, '\0', -1);
        }

        /**
         * Cria uma tecla de dígito.
         *
         * @param digit dígito entre 0 e 9
         * @return tecla criada
         */
        public static KeyEvent digit(int digit) {
            return new KeyEvent(KeyType.DIGIT, (char) ('0' + digit), digit);
        }

        /**
         * Cria uma tecla de caractere comum.
         *
         * @param character caractere digitado
         * @return tecla criada
         */
        public static KeyEvent ofChar(char character) {
            return new KeyEvent(KeyType.CHAR, character, -1);
        }
    }

    /**
     * Tamanho do terminal em colunas e linhas.
     *
     * @param columns largura em colunas
     * @param rows    altura em linhas
     */
    public record Size(int columns, int rows) {}

    /** Nome da thread que restaura o terminal ao encerrar a JVM. */
    private static final String SHUTDOWN_HOOK_NAME = "rpg-cli-tui-restore";

    private final RawTerminalMode rawMode = new RawTerminalMode();
    private final TerminalScreen screen = new TerminalScreen();
    private final TerminalSizeReader sizeReader = new TerminalSizeReader();
    private final TerminalKeyPoller keyPoller = new TerminalKeyPoller(sizeReader);
    private Thread shutdownHook;

    /**
     * Informa se a TUI pode usar o terminal interativo.
     *
     * @return {@code true} quando o modo raw está ligado
     */
    public boolean isInteractiveTty() {
        return rawMode.isActive();
    }

    /** Prepara o terminal: modo raw, tela alternativa e tamanho inicial. */
    public synchronized void enterTui() {
        if (rawMode.isActive() || !hasInteractiveConsole()) {
            return;
        }
        if (!rawMode.enter()) {
            return;
        }

        installShutdownHook();
        screen.enter();
        keyPoller.rememberSize(sizeReader.query(true));
    }

    /** Restaura o terminal, saindo do modo raw e da tela alternativa. */
    @Override
    public synchronized void close() {
        restoreQuietly();
        removeShutdownHook();
    }

    /**
     * Devolve o tamanho atual do terminal.
     *
     * @return largura e altura atuais
     */
    public Size getCurrentSize() {
        Size currentSize = sizeReader.query(rawMode.isActive());
        keyPoller.rememberSize(currentSize);
        return currentSize;
    }

    /**
     * Desenha um quadro na tela.
     *
     * @param frameText texto do quadro
     */
    public void paintFrame(String frameText) {
        screen.paint(frameText);
    }

    /**
     * Limpa a tela e desenha um quadro.
     *
     * @param frameText texto do quadro
     */
    public void clearAndPaintFrame(String frameText) {
        screen.clearAndPaint(frameText);
    }

    /**
     * Espera uma tecla e avisa quando a janela muda de tamanho.
     *
     * @param resizeAction ação executada no redimensionamento
     * @return próxima tecla, ou {@link KeyType#EOF}
     */
    public KeyEvent readKeyWatchingResize(Runnable resizeAction) {
        return keyPoller.poll(rawMode.isActive(), resizeAction);
    }

    private static boolean hasInteractiveConsole() {
        var console = System.console();
        return console != null
                && console.isTerminal()
                && !"dumb".equalsIgnoreCase(System.getenv("TERM"));
    }

    private void installShutdownHook() {
        shutdownHook = new Thread(this::restoreQuietly, SHUTDOWN_HOOK_NAME);
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }

    private void removeShutdownHook() {
        if (shutdownHook == null) {
            return;
        }
        try {
            Runtime.getRuntime().removeShutdownHook(shutdownHook);
        } catch (IllegalStateException ignored) {
            // A JVM já está em desligamento.
        }
        shutdownHook = null;
    }

    private void restoreQuietly() {
        screen.exit();
        rawMode.restore();
    }
}

package dete.org.view.terminal.tui.style;

/**
 * Paleta de cores ANSI TrueColor e utilitários de composição de linhas
 * com largura visual exata para a TUI de combate.
 */
public final class AnsiStyle {

    /**
     * Cor RGB usada nos textos e fundos.
     *
     * @param red   canal vermelho, de 0 a 255
     * @param green canal verde, de 0 a 255
     * @param blue  canal azul, de 0 a 255
     */
    public record Rgb(int red, int green, int blue) {

        /**
         * Devolve a sequência ANSI que usa a cor como texto.
         *
         * @return sequência de primeiro plano
         */
        public String foreground() {
            return "\033[38;2;" + red + ";" + green + ";" + blue + "m";
        }

        /**
         * Devolve a sequência ANSI que usa a cor como fundo.
         *
         * @return sequência de segundo plano
         */
        public String background() {
            return "\033[48;2;" + red + ";" + green + ";" + blue + "m";
        }
    }

    // Fundos (fidelidade ao PNG)
    public static final Rgb BG_OUTER = new Rgb(11, 16, 24);
    public static final Rgb BG_ENEMY = new Rgb(27, 25, 32);
    public static final Rgb BG_PANEL = new Rgb(16, 25, 36);
    public static final Rgb BG_PLAYER = new Rgb(16, 29, 39);
    public static final Rgb BG_HIST_ALERT = new Rgb(45, 32, 40);
    public static final Rgb BG_HIST_FOCUS = new Rgb(24, 41, 56);

    // Botões de decisão
    public static final Rgb BG_BTN_ATTACK_ACTIVE = new Rgb(80, 48, 57);
    public static final Rgb BG_BTN_ATTACK_INACTIVE = new Rgb(43, 29, 36);
    public static final Rgb BG_BTN_DEFEND_ACTIVE = new Rgb(41, 64, 96);
    public static final Rgb BG_BTN_DEFEND_INACTIVE = new Rgb(32, 44, 64);
    public static final Rgb BG_BTN_ITEM_ACTIVE = new Rgb(60, 49, 94);
    public static final Rgb BG_BTN_ITEM_INACTIVE = new Rgb(42, 37, 65);
    public static final Rgb BG_BTN_BACK_ACTIVE = new Rgb(55, 68, 84);
    public static final Rgb BG_BTN_BACK_INACTIVE = new Rgb(26, 38, 50);

    // Cores de texto e bordas
    public static final Rgb FG_BORDER = new Rgb(87, 116, 138);
    public static final Rgb FG_CYAN = new Rgb(128, 232, 240);
    public static final Rgb FG_WHITE = new Rgb(231, 238, 245);
    public static final Rgb FG_MUTED = new Rgb(164, 182, 200);
    public static final Rgb FG_DIM = new Rgb(110, 128, 146);
    public static final Rgb FG_GOLD = new Rgb(255, 210, 138);
    public static final Rgb FG_CORAL = new Rgb(220, 145, 106);
    public static final Rgb FG_SALMON = new Rgb(255, 157, 153);
    public static final Rgb FG_PURPLE = new Rgb(198, 172, 255);
    public static final Rgb FG_GREEN = new Rgb(172, 233, 161);
    public static final Rgb FG_ARMOR = new Rgb(159, 196, 227);

    public static final String RESET = "\033[0m";

    private static final boolean COLOR_ENABLED = detectColorEnabled();

    private AnsiStyle() {}

    /**
     * Corta um texto para caber em uma largura, acrescentando reticências
     * quando precisa cortar.
     *
     * @param text           texto original
     * @param maximumColumns largura máxima em colunas
     * @return texto cortado
     */
    public static String truncatePlain(String text, int maximumColumns) {
        if (text == null || maximumColumns <= 0) {
            return "";
        }
        if (text.length() <= maximumColumns) {
            return text;
        }
        if (maximumColumns <= 3) {
            return text.substring(0, maximumColumns);
        }
        return text.substring(0, maximumColumns - 3) + "...";
    }

    /**
     * Repete um caractere a quantidade pedida.
     *
     * @param character caractere repetido
     * @param count     quantidade de repetições
     * @return texto com o caractere repetido
     */
    public static String repeat(char character, int count) {
        if (count <= 0) {
            return "";
        }
        return String.valueOf(character).repeat(count);
    }

    private static boolean detectColorEnabled() {
        String noColor = System.getenv("NO_COLOR");
        if (noColor != null && !noColor.isEmpty()) {
            return false;
        }

        String terminalName = System.getenv("TERM");
        var console = System.console();
        return console != null
                && console.isTerminal()
                && !"dumb".equalsIgnoreCase(terminalName);
    }

    /**
     * Construtor de linha com controle estrito de largura visível para evitar
     * desalinhamento de bordas independentemente de códigos ANSI.
     */
    public static final class LineBuilder {
        private final StringBuilder stringBuilder = new StringBuilder(256);
        private int visibleLength = 0;

        /**
         * Acrescenta texto com as cores pedidas.
         *
         * @param text       texto acrescentado
         * @param foreground cor do texto, ou {@code null}
         * @param background cor de fundo, ou {@code null}
         * @return esta linha, para encadear chamadas
         */
        public LineBuilder append(String text, Rgb foreground, Rgb background) {
            return append(text, foreground, background, false);
        }

        /**
         * Acrescenta texto com cores e negrito opcional.
         *
         * @param text       texto acrescentado
         * @param foreground cor do texto, ou {@code null}
         * @param background cor de fundo, ou {@code null}
         * @param bold       se o texto usa negrito
         * @return esta linha, para encadear chamadas
         */
        public LineBuilder append(String text, Rgb foreground, Rgb background, boolean bold) {
            if (text == null || text.isEmpty()) {
                return this;
            }
            if (COLOR_ENABLED) {
                if (background != null) {
                    stringBuilder.append(background.background());
                }
                if (foreground != null) {
                    stringBuilder.append(foreground.foreground());
                }
                if (bold) {
                    stringBuilder.append("\033[1m");
                }
            }
            stringBuilder.append(text);
            if (COLOR_ENABLED && bold) {
                stringBuilder.append("\033[22m");
            }
            visibleLength += text.length();
            return this;
        }

        /**
         * Acrescenta espaços com a cor de fundo pedida.
         *
         * @param count      quantidade de espaços
         * @param background cor de fundo
         * @return esta linha, para encadear chamadas
         */
        public LineBuilder appendSpaces(int count, Rgb background) {
            if (count <= 0) {
                return this;
            }
            return append(repeat(' ', count), null, background, false);
        }

        /**
         * Completa a linha com espaços até a largura pedida.
         *
         * @param targetWidth largura final
         * @param background  cor de fundo dos espaços
         * @return esta linha, para encadear chamadas
         */
        public LineBuilder padTo(int targetWidth, Rgb background) {
            if (visibleLength < targetWidth) {
                appendSpaces(targetWidth - visibleLength, background);
            }
            return this;
        }

        /**
         * Devolve a largura visível já escrita, sem contar códigos ANSI.
         *
         * @return largura visível
         */
        public int visibleLength() {
            return visibleLength;
        }

        /**
         * Finaliza a linha, acrescentando o reset de cores quando necessário.
         *
         * @return texto pronto
         */
        public String finish() {
            if (COLOR_ENABLED) {
                stringBuilder.append(RESET);
            }
            return stringBuilder.toString();
        }
    }
}

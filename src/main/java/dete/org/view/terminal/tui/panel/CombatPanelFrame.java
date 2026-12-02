package dete.org.view.terminal.tui.panel;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.style.AnsiStyle.Rgb;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Desenha as bordas e as linhas em branco dos painéis.
 *
 * <p>Usa os caracteres de caixa do Unicode quando a saída é UTF-8 e cai
 * para {@code + - |} quando não é. Assim, o alinhamento se mantém em
 * terminais simples.</p>
 */
public final class CombatPanelFrame {

    /** Indica se a saída aceita os caracteres de caixa do Unicode. */
    private static final boolean UTF8_OUTPUT = StandardCharsets.UTF_8.equals(System.out.charset());

    private CombatPanelFrame() {}

    /**
     * Devolve o caractere do canto superior esquerdo.
     *
     * @return caractere de borda
     */
    private static char boxTopLeft() {
        return UTF8_OUTPUT ? '┌' : '+';
    }

    /**
     * Devolve o caractere do canto superior direito.
     *
     * @return caractere de borda
     */
    private static char boxTopRight() {
        return UTF8_OUTPUT ? '┐' : '+';
    }

    /**
     * Devolve o caractere do canto inferior esquerdo.
     *
     * @return caractere de borda
     */
    private static char boxBottomLeft() {
        return UTF8_OUTPUT ? '└' : '+';
    }

    /**
     * Devolve o caractere do canto inferior direito.
     *
     * @return caractere de borda
     */
    private static char boxBottomRight() {
        return UTF8_OUTPUT ? '┘' : '+';
    }

    /**
     * Devolve o caractere da borda horizontal.
     *
     * @return caractere de borda
     */
    private static char boxHorizontal() {
        return UTF8_OUTPUT ? '─' : '-';
    }

    /**
     * Devolve o caractere da borda vertical.
     *
     * @return caractere de borda
     */
    public static char boxVertical() {
        return UTF8_OUTPUT ? '│' : '|';
    }

    /**
     * Monta uma linha em branco com a largura pedida.
     *
     * @param width      largura da linha
     * @param background cor de fundo
     * @return linha pronta
     */
    public static String blankLine(int width, Rgb background) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.padTo(width, background);
        return lineBuilder.finish();
    }

    /**
     * Monta a borda superior externa do quadro.
     *
     * @param frameWidth largura do quadro
     * @return linha pronta
     */
    public static String buildOuterTopBorder(int frameWidth) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.append(
                boxTopLeft() + AnsiStyle.repeat(boxHorizontal(), frameWidth - 2) + boxTopRight(),
                AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return lineBuilder.finish();
    }

    /**
     * Monta a borda inferior externa do quadro.
     *
     * @param frameWidth largura do quadro
     * @return linha pronta
     */
    public static String buildOuterBottomBorder(int frameWidth) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.append(
                boxBottomLeft() + AnsiStyle.repeat(boxHorizontal(), frameWidth - 2) + boxBottomRight(),
                AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return lineBuilder.finish();
    }

    /**
     * Monta uma linha em branco interna ao quadro, com as bordas laterais.
     *
     * @param frameWidth largura do quadro
     * @return linha pronta
     */
    public static String buildOuterBlankRow(int frameWidth) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.append(String.valueOf(boxVertical()), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        lineBuilder.appendSpaces(frameWidth - 2, AnsiStyle.BG_OUTER);
        lineBuilder.append(String.valueOf(boxVertical()), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return lineBuilder.finish();
    }

    /**
     * Acrescenta a borda superior de um painel interno, com título.
     *
     * @param lineBuilder    linha que recebe a borda
     * @param title          título do painel
     * @param titleColor     cor do título
     * @param panelOuterWidth largura externa do painel
     */
    public static void appendPanelTop(LineBuilder lineBuilder,
                                      String title,
                                      Rgb titleColor,
                                      int panelOuterWidth) {
        String prefix = "+- ";
        String visibleTitle = title;
        int fixedWidth = prefix.length() + 2;

        if (visibleTitle.length() + fixedWidth > panelOuterWidth) {
            visibleTitle = AnsiStyle.truncatePlain(visibleTitle, Math.max(1, panelOuterWidth - fixedWidth));
        }

        int dashCount = Math.max(0, panelOuterWidth - prefix.length() - visibleTitle.length() - 2);
        lineBuilder.append("+- ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        lineBuilder.append(visibleTitle, titleColor, AnsiStyle.BG_OUTER);
        lineBuilder.append(" " + AnsiStyle.repeat('-', dashCount) + "+",
                AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
    }

    /**
     * Acrescenta a borda inferior de um painel interno.
     *
     * @param lineBuilder    linha que recebe a borda
     * @param panelOuterWidth largura externa do painel
     */
    public static void appendPanelBottom(LineBuilder lineBuilder, int panelOuterWidth) {
        lineBuilder.append("+" + AnsiStyle.repeat('-', Math.max(0, panelOuterWidth - 2)) + "+",
                AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
    }

    /**
     * Acrescenta um painel completo, com borda superior, conteúdo e borda
     * inferior.
     *
     * @param frameLines linhas do quadro que recebem o painel
     * @param title      título do painel
     * @param titleColor cor do título
     * @param width      largura externa do painel
     * @param contentRows linhas de conteúdo do painel
     */
    public static void appendFullPanel(List<String> frameLines,
                                       String title,
                                       Rgb titleColor,
                                       int width,
                                       List<String> contentRows) {
        frameLines.add(fullPanelTop(title, titleColor, width));
        for (String contentRow : contentRows) {
            frameLines.add(wrapFullPanelContent(contentRow));
        }
        frameLines.add(fullPanelBottom(width));
    }

    /**
     * Monta a borda superior de um painel completo.
     *
     * @param title      título do painel
     * @param titleColor cor do título
     * @param width      largura externa do painel
     * @return linha pronta
     */
    public static String fullPanelTop(String title, Rgb titleColor, int width) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.append(boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        appendPanelTop(lineBuilder, title, titleColor, width);
        lineBuilder.append(" " + boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return lineBuilder.finish();
    }

    /**
     * Monta a borda inferior de um painel completo.
     *
     * @param width largura externa do painel
     * @return linha pronta
     */
    public static String fullPanelBottom(int width) {
        LineBuilder lineBuilder = new LineBuilder();
        lineBuilder.append(boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        appendPanelBottom(lineBuilder, width);
        lineBuilder.append(" " + boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return lineBuilder.finish();
    }

    /**
     * Envolve uma linha de conteúdo com as bordas laterais do quadro.
     *
     * @param content conteúdo já preenchido até a largura interna
     * @return linha pronta
     */
    public static String wrapFullPanelContent(String content) {
        LineBuilder prefix = new LineBuilder();
        prefix.append(boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        prefix.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        prefix.appendSpaces(1, AnsiStyle.BG_OUTER);

        LineBuilder suffix = new LineBuilder();
        suffix.appendSpaces(1, AnsiStyle.BG_OUTER);
        suffix.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        suffix.append(" " + boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);

        return prefix.finish() + content + suffix.finish();
    }
}

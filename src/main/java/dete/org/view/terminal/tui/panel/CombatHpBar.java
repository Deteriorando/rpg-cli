package dete.org.view.terminal.tui.panel;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.style.AnsiStyle.Rgb;

/**
 * Desenha a barra de vida usada nos painéis de combate.
 */
public final class CombatHpBar {

    /** Vida mínima usada no cálculo da proporção, para evitar divisão por zero. */
    private static final double MINIMUM_MAXIMUM_LIFE = 1.0;

    private CombatHpBar() {}

    /**
     * Acrescenta uma barra de vida à linha.
     *
     * @param lineBuilder  linha que recebe a barra
     * @param currentValue vida atual
     * @param maximumValue vida máxima
     * @param barWidth     largura interna da barra
     * @param fillColor    cor da parte preenchida
     * @param background   cor de fundo
     */
    public static void append(LineBuilder lineBuilder,
                              double currentValue,
                              double maximumValue,
                              int barWidth,
                              Rgb fillColor,
                              Rgb background) {
        double safeMaximum = Math.max(MINIMUM_MAXIMUM_LIFE, maximumValue);
        double ratio = Math.clamp(currentValue / safeMaximum, 0.0, 1.0);

        int filledWidth = (int) Math.round(ratio * barWidth);
        if (currentValue > 0 && filledWidth == 0) {
            filledWidth = 1;
        }
        int emptyWidth = Math.max(0, barWidth - filledWidth);

        lineBuilder.append("[", AnsiStyle.FG_BORDER, background);
        lineBuilder.append(AnsiStyle.repeat('#', filledWidth), fillColor, background);
        lineBuilder.append(AnsiStyle.repeat('-', emptyWidth), AnsiStyle.FG_DIM, background);
        lineBuilder.append("]", AnsiStyle.FG_BORDER, background);
    }
}

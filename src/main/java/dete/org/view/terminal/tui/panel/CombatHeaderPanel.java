package dete.org.view.terminal.tui.panel;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;

/**
 * Monta a linha de cabeçalho do quadro de combate.
 */
public final class CombatHeaderPanel {

    private CombatHeaderPanel() {}

    /**
     * Monta o cabeçalho com o título do jogo e a rodada, encolhendo o texto
     * quando a largura não permite os dois completos.
     *
     * @param innerWidth largura interna disponível
     * @param round      rodada atual
     * @return linha pronta do cabeçalho
     */
    public static String build(int innerWidth, int round) {
        String leftTitle = "RPG CLI";
        String rightTitle = String.format("COMBATE / RODADA %02d", round);

        if (leftTitle.length() + 2 + rightTitle.length() > innerWidth) {
            rightTitle = String.format("RODADA %02d", round);
        }
        if (leftTitle.length() + 1 + rightTitle.length() > innerWidth) {
            rightTitle = String.format("R%02d", round);
        }

        int gap = Math.max(1, innerWidth - leftTitle.length() - rightTitle.length());

        LineBuilder line = new LineBuilder();
        line.append(CombatPanelFrame.boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        line.append(leftTitle, AnsiStyle.FG_CYAN, AnsiStyle.BG_OUTER);
        line.appendSpaces(gap, AnsiStyle.BG_OUTER);
        line.append(rightTitle, AnsiStyle.FG_WHITE, AnsiStyle.BG_OUTER);
        line.append(" " + CombatPanelFrame.boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return line.finish();
    }
}

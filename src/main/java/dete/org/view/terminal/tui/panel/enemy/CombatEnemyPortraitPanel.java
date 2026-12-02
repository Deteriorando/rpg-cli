package dete.org.view.terminal.tui.panel.enemy;

import dete.org.core.entity.entities.Enemy;
import dete.org.view.terminal.tui.panel.CombatHpBar;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;
import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;

import java.util.List;

/**
 * Desenha o painel do inimigo com o retrato em ASCII ao lado dos atributos.
 */
final class CombatEnemyPortraitPanel {

    /** Fração da largura usada pelo retrato. */
    private static final int PORTRAIT_WIDTH_SHARE_PERCENT = 46;

    /** Largura reservada para o divisor entre atributos e retrato. */
    private static final int DIVIDER_WIDTH = 1;

    /** Largura mínima da barra de vida ao lado do retrato. */
    private static final int MINIMUM_BAR_WIDTH = 12;

    /** Largura máxima da barra de vida ao lado do retrato. */
    private static final int MAXIMUM_BAR_WIDTH = 46;

    /** Linha do retrato que mostra o nome. */
    private static final int NAME_ROW = 1;

    /** Linha do retrato que mostra a classe. */
    private static final int CLASS_ROW = 2;

    /** Linha do retrato que mostra o rótulo da vida. */
    private static final int LIFE_LABEL_ROW = 4;

    /** Linha do retrato que mostra a barra de vida. */
    private static final int LIFE_BAR_ROW = 5;

    /** Linha do retrato que mostra os rótulos dos atributos. */
    private static final int STATS_LABEL_ROW = 7;

    /** Linha do retrato que mostra os valores dos atributos. */
    private static final int STATS_VALUE_ROW = 8;

    /** Primeira linha com o divisor vertical entre atributos e retrato. */
    private static final int DIVIDER_FIRST_ROW = 1;

    /** Última linha com o divisor vertical entre atributos e retrato. */
    private static final int DIVIDER_LAST_ROW = 8;

    private CombatEnemyPortraitPanel() {}

    /**
     * Acrescenta as linhas do painel com retrato.
     *
     * @param frameLines  linhas do quadro que recebem o painel
     * @param contentWidth largura interna do painel
     * @param enemy        inimigo exibido
     * @param stats        textos prontos do inimigo
     */
    static void appendRows(List<String> frameLines,
                           int contentWidth,
                           Enemy enemy,
                           CombatEnemyStats stats) {
        int portraitWidth = Math.max(
                CombatAsciiArt.WIDTH + 4,
                contentWidth * PORTRAIT_WIDTH_SHARE_PERCENT / 100);
        int leftWidth = contentWidth - DIVIDER_WIDTH - portraitWidth;
        int barWidth = Math.clamp(leftWidth - 6, MINIMUM_BAR_WIDTH, MAXIMUM_BAR_WIDTH);

        for (int rowIndex = 0; rowIndex < CombatAsciiArt.HEIGHT; rowIndex++) {
            LineBuilder leftLine = new LineBuilder();
            appendLeftRow(leftLine, rowIndex, enemy, leftWidth, barWidth, stats);
            leftLine.padTo(leftWidth, AnsiStyle.BG_ENEMY);

            LineBuilder middleAndRight = new LineBuilder();
            if (rowIndex >= DIVIDER_FIRST_ROW && rowIndex <= DIVIDER_LAST_ROW) {
                middleAndRight.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_ENEMY);
            } else {
                middleAndRight.appendSpaces(1, AnsiStyle.BG_ENEMY);
            }
            CombatAsciiArt.appendCenteredRow(middleAndRight, rowIndex, portraitWidth, AnsiStyle.BG_ENEMY);
            middleAndRight.appendSpaces(1, AnsiStyle.BG_OUTER);
            middleAndRight.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
            middleAndRight.append(" " + CombatPanelFrame.boxVertical(),
                    AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);

            LineBuilder prefixLine = new LineBuilder();
            prefixLine.append(CombatPanelFrame.boxVertical() + " ",
                    AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
            prefixLine.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
            prefixLine.appendSpaces(1, AnsiStyle.BG_OUTER);

            frameLines.add(prefixLine.finish() + leftLine.finish() + middleAndRight.finish());
        }
    }

    private static void appendLeftRow(LineBuilder leftLine,
                                      int rowIndex,
                                      Enemy enemy,
                                      int leftWidth,
                                      int barWidth,
                                      CombatEnemyStats stats) {
        switch (rowIndex) {
            case NAME_ROW -> leftLine.append(
                    "  " + AnsiStyle.truncatePlain(stats.name(), leftWidth - 3),
                    AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
            case CLASS_ROW -> leftLine.append(
                    "  " + AnsiStyle.truncatePlain(stats.className(), leftWidth - 3),
                    AnsiStyle.FG_CORAL, AnsiStyle.BG_ENEMY);
            case LIFE_LABEL_ROW -> CombatEnemyPanelParts.appendLifeLabel(
                    leftLine, barWidth + 2, stats.lifeText(), "VIDA");
            case LIFE_BAR_ROW -> {
                leftLine.append("  ", null, AnsiStyle.BG_ENEMY);
                CombatHpBar.append(leftLine,
                        enemy.getLife().getValue(), enemy.getLife().getMaxValue(),
                        barWidth, AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
            }
            case STATS_LABEL_ROW -> CombatEnemyPanelParts.appendStatsLabels(leftLine, leftWidth);
            case STATS_VALUE_ROW -> CombatEnemyPanelParts.appendStatsValues(leftLine, leftWidth, stats);
            default -> { }
        }
    }
}

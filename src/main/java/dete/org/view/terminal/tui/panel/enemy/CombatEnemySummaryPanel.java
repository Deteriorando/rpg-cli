package dete.org.view.terminal.tui.panel.enemy;

import dete.org.core.entity.entities.Enemy;
import dete.org.view.terminal.tui.panel.CombatHpBar;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;
import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;

import java.util.List;

/**
 * Desenha o painel do inimigo sem retrato, em versão completa ou compacta.
 */
final class CombatEnemySummaryPanel {

    /** Linhas do resumo compacto. */
    private static final int COMPACT_ROW_COUNT = 3;

    /** Linhas do resumo completo. */
    private static final int FULL_ROW_COUNT = 5;

    /** Largura mínima da barra de vida no resumo compacto. */
    private static final int COMPACT_MINIMUM_BAR_WIDTH = 10;

    /** Largura máxima da barra de vida no resumo compacto. */
    private static final int COMPACT_MAXIMUM_BAR_WIDTH = 44;

    /** Largura mínima da barra de vida no resumo completo. */
    private static final int FULL_MINIMUM_BAR_WIDTH = 18;

    /** Largura máxima da barra de vida no resumo completo. */
    private static final int FULL_MAXIMUM_BAR_WIDTH = 52;

    private static final int NAME_ROW = 0;
    private static final int LIFE_LABEL_ROW = 1;
    private static final int LIFE_BAR_ROW = 2;
    private static final int STATS_ROW = 2;
    private static final int FULL_STATS_ROW = 4;

    private CombatEnemySummaryPanel() {}

    /**
     * Acrescenta as linhas do resumo.
     *
     * @param frameLines   linhas do quadro que recebem o painel
     * @param contentWidth largura interna do painel
     * @param enemy        inimigo exibido
     * @param stats        textos prontos do inimigo
     * @param compactStats se o resumo usa a versão compacta
     */
    static void appendRows(List<String> frameLines,
                           int contentWidth,
                           Enemy enemy,
                           CombatEnemyStats stats,
                           boolean compactStats) {
        int rowCount = compactStats ? COMPACT_ROW_COUNT : FULL_ROW_COUNT;
        int compactBarWidth = Math.clamp(
                contentWidth - 11 - stats.lifeText().length(),
                COMPACT_MINIMUM_BAR_WIDTH, COMPACT_MAXIMUM_BAR_WIDTH);

        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            LineBuilder bodyLine = new LineBuilder();
            if (compactStats) {
                appendCompactRow(bodyLine, rowIndex, enemy, contentWidth, compactBarWidth, stats);
            } else {
                appendFullRow(bodyLine, rowIndex, enemy, contentWidth, stats);
            }
            bodyLine.padTo(contentWidth, AnsiStyle.BG_ENEMY);
            frameLines.add(CombatPanelFrame.wrapFullPanelContent(bodyLine.finish()));
        }
    }

    private static void appendCompactRow(LineBuilder bodyLine,
                                         int rowIndex,
                                         Enemy enemy,
                                         int contentWidth,
                                         int barWidth,
                                         CombatEnemyStats stats) {
        switch (rowIndex) {
            case NAME_ROW -> bodyLine.append(
                    "  " + AnsiStyle.truncatePlain(
                            stats.name(), contentWidth - stats.className().length() - 6),
                    AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY)
                    .append(" / " + stats.className(), AnsiStyle.FG_CORAL, AnsiStyle.BG_ENEMY);
            case LIFE_LABEL_ROW -> {
                bodyLine.append("  VIDA  ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
                CombatHpBar.append(bodyLine,
                        enemy.getLife().getValue(), enemy.getLife().getMaxValue(),
                        barWidth, AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
                bodyLine.append(" " + stats.lifeText(), AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
            }
            case STATS_ROW -> appendCompactStats(bodyLine, contentWidth, stats);
            default -> { }
        }
    }

    private static void appendCompactStats(LineBuilder bodyLine,
                                           int contentWidth,
                                           CombatEnemyStats stats) {
        bodyLine.append("  DANO ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        bodyLine.append(stats.damageText(), AnsiStyle.FG_SALMON, AnsiStyle.BG_ENEMY);
        bodyLine.append("   MULT ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        bodyLine.append(stats.multiplierText(), AnsiStyle.FG_PURPLE, AnsiStyle.BG_ENEMY);
        bodyLine.append("   EFEITO ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);

        int remainingWidth = Math.max(4, contentWidth - bodyLine.visibleLength() - 1);
        appendEffect(bodyLine, remainingWidth, stats);
    }

    private static void appendFullRow(LineBuilder bodyLine,
                                      int rowIndex,
                                      Enemy enemy,
                                      int contentWidth,
                                      CombatEnemyStats stats) {
        switch (rowIndex) {
            case NAME_ROW -> bodyLine.append(
                    "  " + AnsiStyle.truncatePlain(
                            stats.name(), contentWidth - stats.className().length() - 6),
                    AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY)
                    .append("  (" + stats.className() + ")", AnsiStyle.FG_CORAL, AnsiStyle.BG_ENEMY);
            case LIFE_LABEL_ROW -> CombatEnemyPanelParts.appendLifeLabel(
                    bodyLine, Math.clamp(contentWidth - 4, 20, 54), stats.lifeText(), "VIDA");
            case LIFE_BAR_ROW -> {
                int barWidth = Math.clamp(contentWidth - 6,
                        FULL_MINIMUM_BAR_WIDTH, FULL_MAXIMUM_BAR_WIDTH);
                bodyLine.append("  ", null, AnsiStyle.BG_ENEMY);
                CombatHpBar.append(bodyLine,
                        enemy.getLife().getValue(), enemy.getLife().getMaxValue(),
                        barWidth, AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
            }
            case FULL_STATS_ROW -> appendFullStats(bodyLine, contentWidth, stats);
            default -> { }
        }
    }

    private static void appendFullStats(LineBuilder bodyLine,
                                        int contentWidth,
                                        CombatEnemyStats stats) {
        bodyLine.append("  DANO ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        bodyLine.append(stats.damageText(), AnsiStyle.FG_SALMON, AnsiStyle.BG_ENEMY);
        bodyLine.append("    MULTIPLICADOR ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        bodyLine.append(stats.multiplierText(), AnsiStyle.FG_PURPLE, AnsiStyle.BG_ENEMY);
        bodyLine.append("    EFEITO ", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);

        int remainingWidth = Math.max(4, contentWidth - bodyLine.visibleLength() - 1);
        appendEffect(bodyLine, remainingWidth, stats);
    }

    private static void appendEffect(LineBuilder bodyLine,
                                     int remainingWidth,
                                     CombatEnemyStats stats) {
        bodyLine.append(AnsiStyle.truncatePlain(stats.effectText(), remainingWidth),
                stats.hasEffect() ? AnsiStyle.FG_CYAN : AnsiStyle.FG_MUTED,
                AnsiStyle.BG_ENEMY);
    }
}

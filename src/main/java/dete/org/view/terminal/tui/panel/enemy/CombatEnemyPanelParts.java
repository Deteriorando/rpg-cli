package dete.org.view.terminal.tui.panel.enemy;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;

/**
 * Peças compartilhadas pelos desenhos do painel do inimigo.
 */
final class CombatEnemyPanelParts {

    private CombatEnemyPanelParts() {}

    /**
     * Acrescenta o rótulo e o texto de vida, alinhados à direita.
     *
     * @param line      linha que recebe o conteúdo
     * @param totalSpan largura total disponível
     * @param lifeText  texto da vida
     * @param label     rótulo, como {@code VIDA}
     */
    static void appendLifeLabel(LineBuilder line,
                                int totalSpan,
                                String lifeText,
                                String label) {
        int spacing = Math.max(1, totalSpan - label.length() - lifeText.length());

        line.append("  ", null, AnsiStyle.BG_ENEMY);
        line.append(label, AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        line.appendSpaces(spacing, AnsiStyle.BG_ENEMY);
        line.append(lifeText, AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
    }

    /**
     * Acrescenta os rótulos das colunas de atributos do retrato.
     *
     * @param line      linha que recebe o conteúdo
     * @param leftWidth largura da coluna de atributos
     */
    static void appendStatsLabels(LineBuilder line, int leftWidth) {
        int firstColumn = 2;
        int secondColumn = secondColumn(leftWidth);
        int thirdColumn = thirdColumn(leftWidth, secondColumn);

        line.appendSpaces(firstColumn, AnsiStyle.BG_ENEMY);
        line.append("DANO", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        line.appendSpaces(Math.max(1, secondColumn - line.visibleLength()), AnsiStyle.BG_ENEMY);
        line.append("MULTIPLICADOR", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
        line.appendSpaces(Math.max(1, thirdColumn - line.visibleLength()), AnsiStyle.BG_ENEMY);
        line.append("EFEITO", AnsiStyle.FG_MUTED, AnsiStyle.BG_ENEMY);
    }

    /**
     * Acrescenta os valores das colunas de atributos do retrato.
     *
     * @param line           linha que recebe o conteúdo
     * @param leftWidth      largura da coluna de atributos
     * @param stats          textos do inimigo
     */
    static void appendStatsValues(LineBuilder line, int leftWidth, CombatEnemyStats stats) {
        int firstColumn = 2;
        int secondColumn = secondColumn(leftWidth);
        int thirdColumn = thirdColumn(leftWidth, secondColumn);

        line.appendSpaces(firstColumn, AnsiStyle.BG_ENEMY);
        line.append(stats.damageText(), AnsiStyle.FG_SALMON, AnsiStyle.BG_ENEMY);
        line.appendSpaces(Math.max(1, secondColumn - line.visibleLength()), AnsiStyle.BG_ENEMY);
        line.append(stats.multiplierText(), AnsiStyle.FG_PURPLE, AnsiStyle.BG_ENEMY);
        line.appendSpaces(Math.max(1, thirdColumn - line.visibleLength()), AnsiStyle.BG_ENEMY);

        int effectBudget = Math.max(4, leftWidth - thirdColumn - 1);
        line.append(AnsiStyle.truncatePlain(stats.effectText(), effectBudget),
                stats.hasEffect() ? AnsiStyle.FG_CYAN : AnsiStyle.FG_MUTED,
                AnsiStyle.BG_ENEMY);
    }

    private static int secondColumn(int leftWidth) {
        return Math.clamp(leftWidth / 3, 12, 18);
    }

    private static int thirdColumn(int leftWidth, int secondColumn) {
        return Math.clamp((leftWidth * 2L) / 3, secondColumn + 16, 38);
    }
}

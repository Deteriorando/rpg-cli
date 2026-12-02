package dete.org.view.terminal.tui.panel.enemy;

import dete.org.core.entity.entities.Enemy;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;
import dete.org.view.terminal.tui.style.AnsiStyle;

import java.util.List;

/**
 * Monta o painel do inimigo.
 *
 * <p>O conteúdo fica em {@link CombatEnemyPortraitPanel}, quando há retrato,
 * ou em {@link CombatEnemySummaryPanel}, quando não há. Esta classe só
 * coloca as bordas e escolhe o desenho.</p>
 */
public final class CombatEnemyPanel {

    /** Bordas e espaçamento interno descontados da largura do quadro. */
    private static final int CONTENT_HORIZONTAL_BORDER = 4;

    private CombatEnemyPanel() {}

    /**
     * Acrescenta as linhas do painel do inimigo.
     *
     * @param frameLines   linhas do quadro que recebem o painel
     * @param innerWidth   largura interna do quadro
     * @param enemy        inimigo exibido
     * @param showPortrait se o retrato em ASCII aparece
     * @param compactStats se o resumo usa a versão compacta
     */
    public static void buildEnemyPanel(List<String> frameLines,
                                       int innerWidth,
                                       Enemy enemy,
                                       boolean showPortrait,
                                       boolean compactStats) {
        frameLines.add(CombatPanelFrame.fullPanelTop("INIMIGO", AnsiStyle.FG_GOLD, innerWidth));

        int contentWidth = innerWidth - CONTENT_HORIZONTAL_BORDER;
        CombatEnemyStats stats = CombatEnemyStats.from(enemy);

        if (showPortrait) {
            CombatEnemyPortraitPanel.appendRows(frameLines, contentWidth, enemy, stats);
        } else {
            CombatEnemySummaryPanel.appendRows(frameLines, contentWidth, enemy, stats, compactStats);
        }

        frameLines.add(CombatPanelFrame.fullPanelBottom(innerWidth));
    }
}

package dete.org.view.terminal.tui.render;

import dete.org.view.terminal.tui.decision.CombatDecisionPanel;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.panel.enemy.CombatEnemyPanel;
import dete.org.view.terminal.tui.panel.CombatHeaderPanel;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;
import dete.org.view.terminal.tui.panel.CombatStatusPanels;

import java.util.ArrayList;
import java.util.List;

/**
 * Monta as linhas do quadro completo da TUI de combate.
 *
 * <p>Recebe as medidas prontas do {@link CombatLayout} e apenas enfileira os
 * painéis na ordem em que aparecem na tela.</p>
 */
public final class CombatScreenComposer {

    private static final int ESTIMATED_LINE_COUNT = 38;

    private CombatScreenComposer() {}

    /**
     * Monta as linhas do quadro, de cima para baixo.
     *
     * @param state estado atual do combate
     * @param plan  medidas do layout
     * @return linhas do quadro, sem margens externas
     */
    public static List<String> compose(CombatTuiState state, CombatLayoutPlan plan) {
        List<String> frameLines = new ArrayList<>(ESTIMATED_LINE_COUNT);

        frameLines.add(CombatPanelFrame.buildOuterTopBorder(plan.frameWidth()));
        frameLines.add(CombatHeaderPanel.build(plan.innerWidth(), state.getRound()));

        addSpacerIfLoose(frameLines, plan);
        CombatEnemyPanel.buildEnemyPanel(frameLines, plan.innerWidth(), state.getEnemy(),
                plan.showPortrait(), plan.compactStats());
        addSpacerIfLoose(frameLines, plan);

        if (plan.sideBySideMiddle()) {
            CombatStatusPanels.buildMiddleRowSideBySide(
                    frameLines, plan.innerWidth(), state, plan.middleInnerRows());
        } else {
            CombatStatusPanels.buildMiddleStacked(
                    frameLines, plan.innerWidth(), state, plan.middleInnerRows());
        }

        addSpacerIfLoose(frameLines, plan);
        CombatDecisionPanel.buildDecisionPanel(
                frameLines, plan.innerWidth(), state, plan.decisionInnerRows());
        frameLines.add(CombatPanelFrame.buildOuterBottomBorder(plan.frameWidth()));

        return frameLines;
    }

    private static void addSpacerIfLoose(List<String> frameLines, CombatLayoutPlan plan) {
        if (plan.looseSpacing()) {
            frameLines.add(CombatPanelFrame.buildOuterBlankRow(plan.frameWidth()));
        }
    }
}

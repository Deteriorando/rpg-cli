package dete.org.view.terminal.tui.decision;

import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.panel.CombatEntityFormatting;

import java.util.ArrayList;
import java.util.List;

import static dete.org.view.terminal.tui.style.AnsiStyle.*;
import static dete.org.view.terminal.tui.decision.DecisionPanelParts.*;

/**
 * Tela do painel de decisão mostrada enquanto o inimigo escolhe sua ação.
 */
public final class DecisionEnemyTurnScreen {

    private DecisionEnemyTurnScreen() {}

    /**
     * Monta as linhas da tela: quem está jogando e um aviso de espera.
     *
     * @param state        estado atual do combate
     * @param contentWidth largura do conteúdo do painel
     * @param panelRows    quantidade de linhas de conteúdo do painel
     * @return linhas prontas do conteúdo
     */
    public static List<String> buildRows(CombatTuiState state, int contentWidth, int panelRows) {
        String enemyName = CombatEntityFormatting.safeName(state.getEnemy().getName(), "Inimigo");
        List<String> rows = new ArrayList<>(panelRows);

        LineBuilder titleRowBuilder = new LineBuilder();
        titleRowBuilder.append("  Turno de " + enemyName + "...", FG_GOLD, BG_PANEL);
        rows.add(finishRow(titleRowBuilder, contentWidth));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        LineBuilder waitingRowBuilder = new LineBuilder();
        waitingRowBuilder.append("  Aguarde a acao do inimigo...", FG_MUTED, BG_PANEL);
        rows.add(finishRow(waitingRowBuilder, contentWidth));

        fillWithBlankRows(rows, contentWidth, panelRows);
        return rows;
    }
}

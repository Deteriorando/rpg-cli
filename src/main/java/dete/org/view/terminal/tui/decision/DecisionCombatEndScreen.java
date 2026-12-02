package dete.org.view.terminal.tui.decision;

import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.Mode;
import dete.org.view.terminal.tui.panel.CombatEntityFormatting;

import java.util.ArrayList;
import java.util.List;

import static dete.org.view.terminal.tui.style.AnsiStyle.*;
import static dete.org.view.terminal.tui.decision.DecisionPanelParts.*;

/**
 * Tela do painel de decisão mostrada quando o combate termina, em vitória
 * ou derrota.
 */
public final class DecisionCombatEndScreen {

    private DecisionCombatEndScreen() {}

    /**
     * Monta as linhas da tela: resultado, botão para voltar ao menu e atalho.
     *
     * @param state        estado atual do combate (modo {@code VICTORY} ou {@code DEFEAT})
     * @param contentWidth largura do conteúdo do painel
     * @param panelRows    quantidade de linhas de conteúdo do painel
     * @return linhas prontas do conteúdo
     */
    public static List<String> buildRows(CombatTuiState state, int contentWidth, int panelRows) {
        boolean isVictory = state.getMode() == Mode.VICTORY;
        List<String> rows = new ArrayList<>(panelRows);

        rows.add(buildBannerRow(state, isVictory, contentWidth));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildBackToMenuButtonRow(isVictory, contentWidth));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildContinueHintRow(contentWidth));
        fillWithBlankRows(rows, contentWidth, panelRows);
        return rows;
    }

    /**
     * Monta a linha em destaque com o resultado do combate e a quantidade
     * de rodadas.
     */
    private static String buildBannerRow(CombatTuiState state, boolean isVictory, int contentWidth) {
        String enemyName = CombatEntityFormatting.safeName(state.getEnemy().getName(), "Inimigo");
        int finalRounds = state.getFinalRounds();

        String bannerText = isVictory
                ? String.format("  VITORIA! Voce derrotou %s em %02d rodada(s)!", enemyName, finalRounds)
                : String.format("  DERROTA! Voce foi derrotado por %s na rodada %02d...", enemyName, finalRounds);

        LineBuilder rowBuilder = new LineBuilder();
        rowBuilder.append(truncatePlain(bannerText, contentWidth - 1),
                isVictory ? FG_GREEN : FG_SALMON, BG_PANEL, true);
        return finishRow(rowBuilder, contentWidth);
    }

    /**
     * Monta a linha com o botão "Voltar ao menu", já selecionado.
     */
    private static String buildBackToMenuButtonRow(boolean isVictory, int contentWidth) {
        int buttonWidth = Math.clamp(contentWidth - 4, 18, 28);

        LineBuilder rowBuilder = startIndentedRow();
        appendButton(rowBuilder, true, "Voltar ao menu", buttonWidth,
                isVictory ? VICTORY_BUTTON_COLORS : DEFEAT_BUTTON_COLORS);
        return finishRow(rowBuilder, contentWidth);
    }

    /**
     * Monta a linha de atalho da tela de fim de combate.
     */
    private static String buildContinueHintRow(int contentWidth) {
        LineBuilder rowBuilder = new LineBuilder();
        rowBuilder.append("  [Enter] ", FG_MUTED, BG_PANEL);
        rowBuilder.append("Continuar", FG_DIM, BG_PANEL);
        return finishRow(rowBuilder, contentWidth);
    }
}

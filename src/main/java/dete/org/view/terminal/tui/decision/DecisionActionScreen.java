package dete.org.view.terminal.tui.decision;

import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.state.CombatTuiState;

import java.util.ArrayList;
import java.util.List;

import static dete.org.view.terminal.tui.style.AnsiStyle.*;
import static dete.org.view.terminal.tui.decision.DecisionPanelParts.*;

/**
 * Tela do painel de decisão em que o jogador escolhe entre atacar,
 * defender ou usar um item.
 */
public final class DecisionActionScreen {

    private static final int ATTACK_ACTION_INDEX = 0;
    private static final int DEFEND_ACTION_INDEX = 1;
    private static final int USE_ITEM_ACTION_INDEX = 2;

    /** Folga mínima de largura, além do título, para mostrar o aviso na mesma linha. */
    private static final int NOTICE_MINIMUM_SPARE_WIDTH = 12;

    /** Largura mínima do painel para mostrar os atalhos por extenso. */
    private static final int MINIMUM_WIDTH_FOR_FULL_HINT = 66;

    private DecisionActionScreen() {}

    /**
     * Monta as linhas da tela: título, botões de ação e atalhos.
     *
     * @param state        estado atual do combate
     * @param contentWidth largura do conteúdo do painel
     * @param panelRows    quantidade de linhas de conteúdo do painel
     * @return linhas prontas do conteúdo
     */
    public static List<String> buildRows(CombatTuiState state, int contentWidth, int panelRows) {
        List<String> rows = new ArrayList<>(panelRows);

        rows.add(buildPromptRow(contentWidth,
                "  Qual sua ação nesta rodada?", FG_WHITE,
                state.getStatusNotice(), state.isNoticeAlert() ? FG_SALMON : FG_GOLD,
                NOTICE_MINIMUM_SPARE_WIDTH));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildButtonsRow(state.getSelectedAction(), contentWidth));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildHintRow(contentWidth));
        fillWithBlankRows(rows, contentWidth, panelRows);
        return rows;
    }

    /**
     * Monta a linha com os três botões de ação, destacando o selecionado.
     */
    private static String buildButtonsRow(int selectedActionIndex, int contentWidth) {
        int buttonWidth = Math.clamp((contentWidth - 8) / 3, 16, 22);

        LineBuilder rowBuilder = startIndentedRow();
        appendButton(rowBuilder, selectedActionIndex == ATTACK_ACTION_INDEX,
                "[1] Atacar", buttonWidth, ATTACK_BUTTON_COLORS);
        rowBuilder.appendSpaces(BUTTON_GAP_WIDTH, BG_PANEL);
        appendButton(rowBuilder, selectedActionIndex == DEFEND_ACTION_INDEX,
                "[2] Defender", buttonWidth, DEFEND_BUTTON_COLORS);
        rowBuilder.appendSpaces(BUTTON_GAP_WIDTH, BG_PANEL);
        appendButton(rowBuilder, selectedActionIndex == USE_ITEM_ACTION_INDEX,
                "[3] Usar item", buttonWidth, ITEM_BUTTON_COLORS);

        return finishRow(rowBuilder, contentWidth);
    }

    /**
     * Monta a linha de atalhos: por extenso quando há espaço e em versão
     * curta quando o painel é estreito.
     */
    private static String buildHintRow(int contentWidth) {
        LineBuilder rowBuilder = new LineBuilder();

        if (contentWidth >= MINIMUM_WIDTH_FOR_FULL_HINT) {
            appendShortcutHint(rowBuilder, "  [<-] [->] ", "Mover");
            appendShortcutHint(rowBuilder, "       [1-3] ", "Ir direto");
            appendShortcutHint(rowBuilder, "        [Enter] ", "Confirmar");
        } else {
            rowBuilder.append(
                    truncatePlain("  [<-/->] Mover  [1-3] Direto  [Enter] OK", contentWidth - 1),
                    FG_MUTED, BG_PANEL);
        }

        return finishRow(rowBuilder, contentWidth);
    }
}

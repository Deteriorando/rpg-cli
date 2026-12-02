package dete.org.view.terminal.tui.panel;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.state.CombatTuiState;

import java.util.List;

/**
 * Monta a faixa do meio do quadro: jogador e histórico.
 *
 * <p>Em terminais largos os dois ficam lado a lado; em terminais estreitos,
 * um sobre o outro. O conteúdo de cada painel fica em
 * {@link CombatPlayerPanel} e {@link CombatHistoryPanel}.</p>
 */
public final class CombatStatusPanels {

    /** Espaço entre os dois painéis lado a lado. */
    private static final int PANEL_GAP = 2;

    /** Fração da largura interna ocupada pelo histórico. */
    private static final double HISTORY_WIDTH_SHARE = 0.59;

    /** Largura externa mínima reservada ao painel do jogador. */
    private static final int MINIMUM_PLAYER_OUTER_WIDTH = 36;

    /** Bordas e espaçamento interno descontados de cada painel. */
    private static final int PANEL_INNER_HORIZONTAL_BORDER = 4;

    /** Altura fixa do painel do jogador quando os painéis ficam empilhados. */
    private static final int STACKED_PLAYER_ROWS = 3;

    private CombatStatusPanels() {}

    /**
     * Monta jogador e histórico lado a lado.
     *
     * @param frameLines linhas do quadro que recebem a faixa
     * @param innerWidth largura interna do quadro
     * @param state      estado atual do combate
     * @param rows       altura interna da faixa
     */
    public static void buildMiddleRowSideBySide(List<String> frameLines,
                                                int innerWidth,
                                                CombatTuiState state,
                                                int rows) {
        int historyOuterWidth = historyOuterWidth(innerWidth);
        int playerOuterWidth = innerWidth - PANEL_GAP - historyOuterWidth;

        frameLines.add(buildSideBySideTopBorder(historyOuterWidth, playerOuterWidth));

        int historyContentWidth = historyOuterWidth - PANEL_INNER_HORIZONTAL_BORDER;
        int playerContentWidth = playerOuterWidth - PANEL_INNER_HORIZONTAL_BORDER;

        List<String> historyRows = CombatHistoryPanel.buildRows(state, historyContentWidth, rows);
        List<String> playerRows = CombatPlayerPanel.buildRows(state.getPlayer(), playerContentWidth, rows);

        for (int rowIndex = 0; rowIndex < rows; rowIndex++) {
            frameLines.add(buildSideBySideRow(
                    historyRows.get(rowIndex),
                    playerRows.get(rowIndex)));
        }

        frameLines.add(buildSideBySideBottomBorder(historyOuterWidth, playerOuterWidth));
    }

    /**
     * Monta o painel do jogador sobre o histórico.
     *
     * @param frameLines linhas do quadro que recebem a faixa
     * @param innerWidth largura interna do quadro
     * @param state      estado atual do combate
     * @param rows       altura interna do histórico
     */
    public static void buildMiddleStacked(List<String> frameLines,
                                          int innerWidth,
                                          CombatTuiState state,
                                          int rows) {
        int contentWidth = innerWidth - PANEL_INNER_HORIZONTAL_BORDER;

        CombatPanelFrame.appendFullPanel(frameLines, "JOGADOR", AnsiStyle.FG_CYAN, innerWidth,
                CombatPlayerPanel.buildRows(state.getPlayer(), contentWidth, STACKED_PLAYER_ROWS));
        CombatPanelFrame.appendFullPanel(frameLines, "HISTORICO", AnsiStyle.FG_MUTED, innerWidth,
                CombatHistoryPanel.buildRows(state, contentWidth, rows));
    }

    private static int historyOuterWidth(int innerWidth) {
        int availableWidth = innerWidth - PANEL_GAP;
        int proportionalWidth = (int) Math.round(availableWidth * HISTORY_WIDTH_SHARE);
        return Math.min(proportionalWidth, availableWidth - MINIMUM_PLAYER_OUTER_WIDTH);
    }

    private static String buildSideBySideTopBorder(int historyOuterWidth, int playerOuterWidth) {
        LineBuilder border = new LineBuilder();
        border.append(CombatPanelFrame.boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        CombatPanelFrame.appendPanelTop(border, "HISTORICO", AnsiStyle.FG_MUTED, historyOuterWidth);
        border.appendSpaces(PANEL_GAP, AnsiStyle.BG_OUTER);
        CombatPanelFrame.appendPanelTop(border, "JOGADOR", AnsiStyle.FG_CYAN, playerOuterWidth);
        border.append(" " + CombatPanelFrame.boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return border.finish();
    }

    private static String buildSideBySideRow(String historyRow, String playerRow) {
        LineBuilder prefix = new LineBuilder();
        prefix.append(CombatPanelFrame.boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        prefix.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        prefix.appendSpaces(1, AnsiStyle.BG_OUTER);

        LineBuilder middle = new LineBuilder();
        middle.appendSpaces(1, AnsiStyle.BG_OUTER);
        middle.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        middle.appendSpaces(PANEL_GAP, AnsiStyle.BG_OUTER);
        middle.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        middle.appendSpaces(1, AnsiStyle.BG_OUTER);

        LineBuilder suffix = new LineBuilder();
        suffix.appendSpaces(1, AnsiStyle.BG_OUTER);
        suffix.append("|", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        suffix.append(" " + CombatPanelFrame.boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);

        return prefix.finish() + historyRow + middle.finish() + playerRow + suffix.finish();
    }

    private static String buildSideBySideBottomBorder(int historyOuterWidth, int playerOuterWidth) {
        LineBuilder border = new LineBuilder();
        border.append(CombatPanelFrame.boxVertical() + " ", AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        CombatPanelFrame.appendPanelBottom(border, historyOuterWidth);
        border.appendSpaces(PANEL_GAP, AnsiStyle.BG_OUTER);
        CombatPanelFrame.appendPanelBottom(border, playerOuterWidth);
        border.append(" " + CombatPanelFrame.boxVertical(), AnsiStyle.FG_BORDER, AnsiStyle.BG_OUTER);
        return border.finish();
    }
}

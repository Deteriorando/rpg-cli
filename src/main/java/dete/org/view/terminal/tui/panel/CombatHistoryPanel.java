package dete.org.view.terminal.tui.panel;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.style.AnsiStyle.Rgb;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.EventKind;
import dete.org.view.terminal.tui.state.CombatTuiState.HistoryEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Monta as linhas do painel de histórico.
 *
 * <p>Mostra os eventos mais recentes primeiro, com cor por tipo de evento e
 * destaque na última linha.</p>
 */
public final class CombatHistoryPanel {

    /** Largura mínima usada no texto de boas-vindas do histórico vazio. */
    private static final int MINIMUM_EMPTY_MESSAGE_WIDTH = 8;

    /** Espaço reservado à esquerda do texto de boas-vindas. */
    private static final int EMPTY_MESSAGE_INDENT = 9;

    /** Altura a partir da qual o histórico ganha uma linha em branco. */
    private static final int SPACED_HISTORY_MINIMUM_ROWS = 6;

    /** Altura a partir da qual sobra uma linha no fim do histórico. */
    private static final int RESERVED_FOOTER_MINIMUM_ROWS = 7;

    private CombatHistoryPanel() {}

    /**
     * Monta as linhas do painel de histórico.
     *
     * @param state     estado atual do combate
     * @param width     largura interna do painel
     * @param totalRows altura do painel
     * @return linhas na ordem em que aparecem
     */
    public static List<String> buildRows(CombatTuiState state, int width, int totalRows) {
        List<String> rows = new ArrayList<>(totalRows);
        List<HistoryEntry> entries = state.getHistorySnapshot();

        rows.add(buildHeaderRow(width));

        int firstEventRow = 1;
        if (totalRows >= SPACED_HISTORY_MINIMUM_ROWS) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PANEL));
            firstEventRow = 2;
        }

        int reservedFooterRows = totalRows >= RESERVED_FOOTER_MINIMUM_ROWS ? 1 : 0;
        int maximumVisibleEvents = Math.max(1, totalRows - firstEventRow - reservedFooterRows);

        if (entries.isEmpty()) {
            rows.add(buildEmptyRow(state, width));
        } else {
            int visibleEventCount = Math.min(maximumVisibleEvents, entries.size());
            for (int eventIndex = 0; eventIndex < visibleEventCount; eventIndex++) {
                rows.add(buildEventRow(entries.get(eventIndex), eventIndex == 0, width));
            }
        }

        while (rows.size() < totalRows) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PANEL));
        }
        return rows;
    }

    private static String buildHeaderRow(int width) {
        LineBuilder header = new LineBuilder();
        header.append("  ROD.  EVENTO", AnsiStyle.FG_MUTED, AnsiStyle.BG_PANEL);
        header.padTo(width, AnsiStyle.BG_PANEL);
        return header.finish();
    }

    private static String buildEmptyRow(CombatTuiState state, int width) {
        String enemyName = CombatEntityFormatting.safeName(state.getEnemy().getName(), "Inimigo");
        int messageWidth = Math.max(MINIMUM_EMPTY_MESSAGE_WIDTH, width - EMPTY_MESSAGE_INDENT);
        String message = AnsiStyle.truncatePlain(
                "Combate iniciado contra " + enemyName + ".", messageWidth);

        LineBuilder row = new LineBuilder();
        row.append("  --    ", AnsiStyle.FG_DIM, AnsiStyle.BG_PANEL);
        row.append(message, AnsiStyle.FG_MUTED, AnsiStyle.BG_PANEL);
        row.padTo(width, AnsiStyle.BG_PANEL);
        return row.finish();
    }

    private static String buildEventRow(HistoryEntry entry, boolean latest, int width) {
        boolean alertRow = latest && entry.kind() == EventKind.CRITICAL_ENEMY;
        Rgb rowBackground = alertRow ? AnsiStyle.BG_HIST_ALERT : AnsiStyle.BG_PANEL;
        Rgb roundColor = alertRow ? AnsiStyle.FG_MUTED : AnsiStyle.FG_DIM;
        Rgb messageColor = messageColor(entry.kind());

        LineBuilder row = new LineBuilder();
        if (latest) {
            row.append(" ", null, AnsiStyle.BG_PANEL);
            row.append(" " + String.format("%02d", entry.round()) + "    ", roundColor, rowBackground);
            int messageBudget = width - row.visibleLength() - 1;
            row.append(AnsiStyle.truncatePlain(entry.message(), messageBudget), messageColor, rowBackground);
            row.padTo(Math.max(1, width - 1), rowBackground);
            row.padTo(width, AnsiStyle.BG_PANEL);
        } else {
            row.append("  " + String.format("%02d", entry.round()) + "    ", roundColor, AnsiStyle.BG_PANEL);
            int messageBudget = width - row.visibleLength();
            row.append(AnsiStyle.truncatePlain(entry.message(), messageBudget),
                    messageColor, AnsiStyle.BG_PANEL);
            row.padTo(width, AnsiStyle.BG_PANEL);
        }
        return row.finish();
    }

    private static Rgb messageColor(EventKind kind) {
        return switch (kind) {
            case CRITICAL_ENEMY -> AnsiStyle.FG_SALMON;
            case PLAYER_CRITICAL -> AnsiStyle.FG_GOLD;
            case DEFENSE -> AnsiStyle.FG_CYAN;
            case HEAL -> AnsiStyle.FG_GREEN;
            default -> AnsiStyle.FG_WHITE;
        };
    }
}

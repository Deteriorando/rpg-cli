package dete.org.view.terminal.tui.render;

import dete.org.core.entity.entities.Enemy;
import dete.org.core.entity.entities.Player;
import dete.org.core.inventory.Inventory.InventorySlot;
import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.HistoryEntry;
import dete.org.view.terminal.tui.panel.CombatItemLabels;
import dete.org.view.terminal.tui.panel.CombatEntityFormatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenha a versão reduzida da tela de combate.
 *
 * <p>Usada quando o terminal é pequeno demais para o quadro completo ou
 * quando o quadro normal não cabe na altura. Mantém visíveis o inimigo, o
 * jogador, a última linha do histórico e a escolha atual.</p>
 */
public final class CombatCompactRenderer {

    private CombatCompactRenderer() {}

    /**
     * Monta a tela compacta.
     *
     * @param state               estado atual do combate
     * @param plan                medidas do layout
     * @param interactiveTerminal se o destino é um terminal interativo
     * @return texto completo da tela
     */
    public static String render(CombatTuiState state, CombatLayoutPlan plan, boolean interactiveTerminal) {
        int columns = plan.columns();
        List<String> lines = new ArrayList<>();

        lines.add(headerLine(state, columns));
        lines.add(enemyLine(state.getEnemy(), columns));
        lines.add(playerLine(state.getPlayer(), columns));
        addHistoryLine(state, columns, lines);

        int detailsToShow = Math.min(lines.size(), plan.rows() - 1);
        lines.subList(detailsToShow, lines.size()).clear();
        lines.add(actionLine(state, columns));

        return CombatFrameAssembler.assemble(lines, plan.withoutHorizontalMargins(), interactiveTerminal);
    }

    private static String headerLine(CombatTuiState state, int columns) {
        LineBuilder header = new LineBuilder();
        header.append(AnsiStyle.truncatePlain(
                        String.format("RPG CLI | RODADA %02d", state.getRound()), columns),
                AnsiStyle.FG_CYAN, AnsiStyle.BG_OUTER);
        header.padTo(columns, AnsiStyle.BG_OUTER);
        return header.finish();
    }

    private static String enemyLine(Enemy enemy, int columns) {
        String text = String.format("INI: %s %d/%d",
                CombatEntityFormatting.safeName(enemy.getName(), "Inimigo"),
                CombatEntityFormatting.displayLife(enemy),
                (int) Math.round(enemy.getLife().getMaxValue()));

        LineBuilder line = new LineBuilder();
        line.append(AnsiStyle.truncatePlain(text, columns), AnsiStyle.FG_GOLD, AnsiStyle.BG_ENEMY);
        line.padTo(columns, AnsiStyle.BG_ENEMY);
        return line.finish();
    }

    private static String playerLine(Player player, int columns) {
        String text = String.format("JOG: %s %d/%d",
                CombatEntityFormatting.safeName(player.getName(), "Jogador"),
                CombatEntityFormatting.displayLife(player),
                (int) Math.round(player.getLife().getMaxValue()));

        LineBuilder line = new LineBuilder();
        line.append(AnsiStyle.truncatePlain(text, columns), AnsiStyle.FG_GREEN, AnsiStyle.BG_PANEL);
        line.padTo(columns, AnsiStyle.BG_PANEL);
        return line.finish();
    }

    private static void addHistoryLine(CombatTuiState state, int columns, List<String> lines) {
        List<HistoryEntry> history = state.getHistorySnapshot();
        if (history.isEmpty()) {
            return;
        }

        HistoryEntry latestEntry = history.get(0);
        LineBuilder line = new LineBuilder();
        line.append(AnsiStyle.truncatePlain(
                        String.format("%02d %s", latestEntry.round(), latestEntry.message()), columns),
                AnsiStyle.FG_WHITE, AnsiStyle.BG_HIST_FOCUS);
        line.padTo(columns, AnsiStyle.BG_HIST_FOCUS);
        lines.add(line.finish());
    }

    private static String actionLine(CombatTuiState state, int columns) {
        String prompt = promptText(state);

        LineBuilder line = new LineBuilder();
        line.append(AnsiStyle.truncatePlain(prompt, columns), AnsiStyle.FG_CYAN, AnsiStyle.BG_PANEL);
        line.padTo(columns, AnsiStyle.BG_PANEL);
        return line.finish();
    }

    private static String promptText(CombatTuiState state) {
        return switch (state.getMode()) {
            case ACTION_SELECT -> (state.getSelectedAction() + 1) + "> 1 Atacar 2 Defender 3 Item";
            case INVENTORY_SELECT -> inventoryPrompt(state);
            case ENEMY_TURN -> "Turno inimigo...";
            case VICTORY -> "VITORIA! [Enter]";
            case DEFEAT -> "DERROTA! [Enter]";
        };
    }

    private static String inventoryPrompt(CombatTuiState state) {
        List<InventorySlot> inventorySlots = state.getPlayer().getInventorySlots();
        int selectedItem = Math.clamp(state.getSelectedItem(), 0, inventorySlots.size());
        return "> " + CombatItemLabels.inventoryLabels(inventorySlots).get(selectedItem);
    }
}

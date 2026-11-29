package dete.org.view.terminal.tui;

import dete.org.core.inventory.Inventory.InventorySlot;
import dete.org.view.terminal.tui.decision.DecisionActionScreen;
import dete.org.view.terminal.tui.decision.DecisionCombatEndScreen;
import dete.org.view.terminal.tui.decision.DecisionEnemyTurnScreen;
import dete.org.view.terminal.tui.decision.DecisionInventoryScreen;

import java.util.List;

import static dete.org.view.terminal.tui.AnsiStyle.FG_CYAN;

/**
 * Monta o painel "DECISAO" da TUI de combate, a parte da tela em que o
 * jogador escolhe o que fazer.
 *
 * <p>Esta classe só escolhe qual tela mostrar, conforme o modo do combate,
 * e coloca a borda e o título. O conteúdo de cada tela fica em uma classe
 * própria:</p>
 * <ul>
 *   <li>{@code ACTION_SELECT}: {@link DecisionActionScreen};</li>
 *   <li>{@code INVENTORY_SELECT}: {@link DecisionInventoryScreen};</li>
 *   <li>{@code ENEMY_TURN}: {@link DecisionEnemyTurnScreen};</li>
 *   <li>{@code VICTORY} e {@code DEFEAT}: {@link DecisionCombatEndScreen}.</li>
 * </ul>
 */
final class CombatDecisionPanel {

    private static final String PANEL_TITLE = "DECISAO";

    private CombatDecisionPanel() {}

    /**
     * Monta o painel de decisão completo, com borda e título, e o adiciona
     * ao final da lista de linhas da tela.
     *
     * @param outputLines linhas da tela que vão receber o painel
     * @param innerWidth  largura interna disponível para o painel
     * @param state       estado atual do combate
     * @param panelRows   quantidade de linhas de conteúdo do painel
     */
    static void buildDecisionPanel(List<String> outputLines,
                                   int innerWidth,
                                   CombatTuiState state,
                                   int panelRows) {
        int contentWidth = innerWidth - 4;

        List<String> contentRows = switch (state.getMode()) {
            case ACTION_SELECT -> DecisionActionScreen.buildRows(state, contentWidth, panelRows);
            case INVENTORY_SELECT -> DecisionInventoryScreen.buildRows(state, contentWidth, panelRows);
            case ENEMY_TURN -> DecisionEnemyTurnScreen.buildRows(state, contentWidth, panelRows);
            case VICTORY, DEFEAT -> DecisionCombatEndScreen.buildRows(state, contentWidth, panelRows);
        };

        CombatPanelFrame.appendFullPanel(outputLines, PANEL_TITLE, FG_CYAN, innerWidth, contentRows);
    }

    /**
     * Monta os textos dos botões do inventário, um por pilha de itens e, no
     * final, o botão {@code [0] Voltar}.
     *
     * @param inventorySlots pilhas de itens da mochila do jogador
     * @return textos dos botões, na ordem em que aparecem na tela
     */
    static List<String> inventoryLabels(List<InventorySlot> inventorySlots) {
        return DecisionInventoryScreen.inventoryLabels(inventorySlots);
    }
}

package dete.org.view.terminal.tui.decision;

import dete.org.core.inventory.Inventory.InventorySlot;
import dete.org.core.inventory.Item;
import dete.org.core.inventory.ItemProperties;
import dete.org.view.terminal.tui.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.CombatTuiState;

import java.util.ArrayList;
import java.util.List;

import static dete.org.view.terminal.tui.AnsiStyle.*;
import static dete.org.view.terminal.tui.decision.DecisionPanelParts.*;

/**
 * Tela do painel de decisão em que o jogador escolhe um item da mochila
 * para usar.
 */
public final class DecisionInventoryScreen {

    /** Folga mínima de largura, além do título, para mostrar o aviso na mesma linha. */
    private static final int NOTICE_MINIMUM_SPARE_WIDTH = 10;

    private static final int MINIMUM_BUTTON_WIDTH = 14;
    private static final int BUTTON_EXTRA_WIDTH = 5;

    private DecisionInventoryScreen() {}

    /**
     * Monta as linhas da tela: título, botões dos itens e atalhos.
     *
     * @param state        estado atual do combate
     * @param contentWidth largura do conteúdo do painel
     * @param panelRows    quantidade de linhas de conteúdo do painel
     * @return linhas prontas do conteúdo
     */
    public static List<String> buildRows(CombatTuiState state, int contentWidth, int panelRows) {
        List<InventorySlot> inventorySlots = state.getPlayer().getInventorySlots();
        state.clampItemSelection(inventorySlots.size());

        List<String> rows = new ArrayList<>(panelRows);

        rows.add(buildPromptRow(contentWidth,
                "  Inventario: escolha um item para usar", FG_CYAN,
                state.getStatusNotice(), FG_SALMON,
                NOTICE_MINIMUM_SPARE_WIDTH));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildButtonsRow(inventoryLabels(inventorySlots), state.getSelectedItem(), contentWidth));
        addSpacerRowIfPanelIsTall(rows, contentWidth, panelRows);

        rows.add(buildHintRow(inventorySlots.size(), contentWidth));
        fillWithBlankRows(rows, contentWidth, panelRows);
        return rows;
    }

    /**
     * Monta os textos dos botões do inventário: um por pilha de itens e, no
     * final, o botão {@code [0] Voltar}.
     *
     * @param inventorySlots pilhas de itens da mochila do jogador
     * @return textos dos botões, na ordem em que aparecem na tela
     */
    public static List<String> inventoryLabels(List<InventorySlot> inventorySlots) {
        List<String> buttonLabels = new ArrayList<>(inventorySlots.size() + 1);

        for (int slotIndex = 0; slotIndex < inventorySlots.size(); slotIndex++) {
            InventorySlot inventorySlot = inventorySlots.get(slotIndex);
            Item item = inventorySlot.getItem();

            String stackQuantityText = item.hasProperty(ItemProperties.STACKABLE)
                    ? " (x" + inventorySlot.getQuantity() + "/" + item.getMaxStackSize() + ")"
                    : "";
            buttonLabels.add("[" + (slotIndex + 1) + "] " + item.getName() + stackQuantityText);
        }

        buttonLabels.add("[0] Voltar");
        return buttonLabels;
    }

    /**
     * Monta a linha de botões como uma janela deslizante: começa no botão
     * anterior ao selecionado (se couber) e para quando não há mais largura
     * para o próximo botão.
     */
    private static String buildButtonsRow(List<String> buttonLabels,
                                          int selectedButtonIndex,
                                          int contentWidth) {
        int availableWidth = contentWidth - 4;
        int firstVisibleIndex = findFirstVisibleButtonIndex(buttonLabels, selectedButtonIndex, availableWidth);
        int backButtonIndex = buttonLabels.size() - 1;

        LineBuilder rowBuilder = startIndentedRow();
        int usedWidth = 0;

        for (int buttonIndex = firstVisibleIndex; buttonIndex < buttonLabels.size(); buttonIndex++) {
            String buttonLabel = buttonLabels.get(buttonIndex);
            int buttonWidth = buttonWidth(buttonLabel, Math.max(MINIMUM_BUTTON_WIDTH, availableWidth));

            boolean hasPreviousButton = usedWidth > 0;
            if (hasPreviousButton && usedWidth + BUTTON_GAP_WIDTH + buttonWidth > availableWidth) {
                break;
            }
            if (hasPreviousButton) {
                rowBuilder.appendSpaces(BUTTON_GAP_WIDTH, BG_PANEL);
                usedWidth += BUTTON_GAP_WIDTH;
            }

            boolean isBackButton = buttonIndex == backButtonIndex;
            appendButton(rowBuilder,
                    buttonIndex == selectedButtonIndex,
                    truncatePlain(buttonLabel, buttonWidth - 4),
                    buttonWidth,
                    isBackButton ? BACK_BUTTON_COLORS : ITEM_BUTTON_COLORS);
            usedWidth += buttonWidth;
        }

        return finishRow(rowBuilder, contentWidth);
    }

    /**
     * Decide qual é o primeiro botão visível: o anterior ao selecionado, se
     * ele couber ao lado do selecionado, ou o próprio selecionado.
     */
    private static int findFirstVisibleButtonIndex(List<String> buttonLabels,
                                                   int selectedButtonIndex,
                                                   int availableWidth) {
        int selectedButtonWidth = buttonWidth(buttonLabels.get(selectedButtonIndex), availableWidth);
        if (selectedButtonIndex == 0) {
            return 0;
        }

        int previousButtonWidth = buttonWidth(buttonLabels.get(selectedButtonIndex - 1), availableWidth);

        boolean previousButtonFits = previousButtonWidth + BUTTON_GAP_WIDTH + selectedButtonWidth <= availableWidth;
        return previousButtonFits ? selectedButtonIndex - 1 : selectedButtonIndex;
    }

    /**
     * Calcula a largura de um botão a partir do seu texto, respeitando o
     * mínimo e o máximo informado.
     */
    private static int buttonWidth(String buttonLabel, int maximumWidth) {
        return Math.clamp(buttonLabel.length() + BUTTON_EXTRA_WIDTH, MINIMUM_BUTTON_WIDTH, maximumWidth);
    }

    /**
     * Monta a linha de atalhos. Sem itens, mostra só a opção de voltar.
     */
    private static String buildHintRow(int itemSlotCount, int contentWidth) {
        String hintText;
        if (itemSlotCount == 0) {
            hintText = "  [0/Esc/Enter] Voltar";
        } else {
            String useItemKeys = itemSlotCount == 1 ? "[1]" : "[1-" + itemSlotCount + "]";
            hintText = "  [<-/->] Mover  " + useItemKeys + " Usar  [0/Esc] Voltar  [Enter] OK";
        }

        LineBuilder rowBuilder = new LineBuilder();
        rowBuilder.append(truncatePlain(hintText, contentWidth - 1), FG_MUTED, BG_PANEL);
        return finishRow(rowBuilder, contentWidth);
    }
}

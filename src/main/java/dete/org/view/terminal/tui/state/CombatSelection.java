package dete.org.view.terminal.tui.state;

/**
 * Seleção atual da TUI de combate.
 *
 * <p>Guarda apenas qual ação e qual item estão selecionados, com as regras de
 * movimento circular. Não conhece tela, histórico nem entidades.</p>
 */
public final class CombatSelection {

    /** Quantidade de ações de combate: atacar, defender e usar item. */
    private static final int ACTION_COUNT = 3;

    private int selectedAction;
    private int selectedItem;

    /**
     * Devolve o índice da ação selecionada.
     *
     * @return índice entre 0 e 2
     */
    public int getSelectedAction() {
        return selectedAction;
    }

    /**
     * Define a ação selecionada, dando a volta quando necessário.
     *
     * @param actionIndex índice da ação
     */
    public void setSelectedAction(int actionIndex) {
        this.selectedAction = Math.floorMod(actionIndex, ACTION_COUNT);
    }

    /**
     * Move a seleção de ação.
     *
     * @param delta quantidade de posições a andar
     */
    public void moveAction(int delta) {
        setSelectedAction(selectedAction + delta);
    }

    /**
     * Devolve o índice do item selecionado.
     *
     * @return índice do item; o último índice representa o botão Voltar
     */
    public int getSelectedItem() {
        return selectedItem;
    }

    /**
     * Volta a seleção de item para o primeiro item.
     *
     * @param slotCount quantidade de pilhas de itens
     */
    public void resetItemSelection(int slotCount) {
        this.selectedItem = 0;
        clampItemSelection(slotCount);
    }

    /**
     * Move a seleção de item, incluindo o botão Voltar no ciclo.
     *
     * @param delta     quantidade de posições a andar
     * @param slotCount quantidade de pilhas de itens
     */
    public void moveItem(int delta, int slotCount) {
        int totalOptions = slotCount + 1;
        this.selectedItem = Math.floorMod(this.selectedItem + delta, totalOptions);
    }

    /**
     * Corrige a seleção de item quando a mochila encolheu.
     *
     * @param slotCount quantidade atual de pilhas de itens
     */
    public void clampItemSelection(int slotCount) {
        int totalOptions = slotCount + 1;
        if (selectedItem < 0 || selectedItem >= totalOptions) {
            selectedItem = 0;
        }
    }
}

package dete.org.view.terminal.tui.input;

import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.Mode;
import dete.org.view.terminal.tui.terminal.TerminalSession;
import dete.org.view.terminal.tui.terminal.TerminalSession.KeyEvent;

import java.util.function.Supplier;

/**
 * Lê a escolha do jogador na TUI de combate.
 *
 * <p>O laço de leitura fica aqui: lê a tecla, traduz para um comando,
 * aplica o comando ao estado de seleção e devolve o código escolhido. A
 * classe não desenha nem toca som; isso é feito pelo
 * {@link CombatInputFeedback} recebido.</p>
 */
public final class CombatInputReader {

    /** Quantidade de ações de combate: atacar, defender e usar item. */
    private static final int ACTION_COUNT = 3;

    /** Primeiro código numérico válido para uma ação. */
    private static final int ACTION_FIRST_CODE = 1;

    /** Código que representa o botão Voltar no inventário. */
    private static final int INVENTORY_BACK_CODE = 0;

    /** Valor interno que indica "continuar lendo". */
    private static final int NO_CHOICE = -1;

    private final TerminalSession terminal;
    private final CombatKeyBindings keyBindings = new CombatKeyBindings();
    private final CombatInputFeedback feedback;
    private final Runnable resizeAction;
    private boolean endOfInputReached;

    /**
     * Cria o leitor de entrada.
     *
     * @param terminal     sessão de terminal usada para ler as teclas
     * @param feedback     retorno visual e sonoro das interações
     * @param resizeAction ação executada quando a janela muda de tamanho
     */
    public CombatInputReader(TerminalSession terminal,
                             CombatInputFeedback feedback,
                             Runnable resizeAction) {
        this.terminal = terminal;
        this.feedback = feedback;
        this.resizeAction = resizeAction;
    }

    /**
     * Informa se a entrada terminou durante uma leitura interativa.
     *
     * @return {@code true} depois de um EOF ou Ctrl+D no modo TTY
     */
    public boolean isEndOfInput() {
        return endOfInputReached;
    }

    /**
     * Lê a escolha do jogador no contexto atual (ação ou inventário).
     *
     * <p>Em TTY, usa setas, números e Enter. Sem TTY, delega para
     * {@code plainInputReader}, que lê uma linha comum.</p>
     *
     * @param state            estado atual do combate
     * @param plainInputReader  leitura usada quando não há TTY
     * @return código escolhido; no inventário, {@code 0} significa Voltar
     */
    public int readChoice(CombatTuiState state, Supplier<Integer> plainInputReader) {
        if (!terminal.isInteractiveTty()) {
            return plainInputReader.get();
        }

        boolean inventoryMode = state.getMode() == Mode.INVENTORY_SELECT;
        while (true) {
            KeyEvent key = terminal.readKeyWatchingResize(resizeAction);
            CombatKeyCommand keyCommand = keyBindings.resolve(key);

            if (keyCommand.command() == CombatCommand.END_OF_INPUT) {
                endOfInputReached = true;
                return inventoryMode ? INVENTORY_BACK_CODE : NO_CHOICE;
            }

            int choice = applyCommand(keyCommand, state, inventoryMode);
            if (choice != NO_CHOICE) {
                return choice;
            }
        }
    }

    /**
     * Espera Enter, espaço ou uma tecla de saída na tela de fim de combate.
     *
     * @return {@code true} se o jogador confirmou a saída
     */
    public boolean waitForExitConfirmation() {
        if (!terminal.isInteractiveTty()) {
            return false;
        }

        while (true) {
            KeyEvent key = terminal.readKeyWatchingResize(resizeAction);
            CombatKeyCommand keyCommand = keyBindings.resolveExit(key);

            switch (keyCommand.command()) {
                case CONFIRM -> {
                    feedback.confirmationRequested();
                    return true;
                }
                case CANCEL, END_OF_INPUT -> {
                    return false;
                }
                default -> { }
            }
        }
    }

    private int applyCommand(CombatKeyCommand keyCommand,
                             CombatTuiState state,
                             boolean inventoryMode) {
        return switch (keyCommand.command()) {
            case MOVE_PREVIOUS -> moveSelection(state, -1, inventoryMode);
            case MOVE_NEXT -> moveSelection(state, 1, inventoryMode);
            case SELECT -> selectDigit(state, keyCommand.digit(), inventoryMode);
            case CONFIRM -> confirmSelection(state, inventoryMode);
            case CANCEL -> cancelSelection(state, inventoryMode);
            case IGNORE, END_OF_INPUT -> NO_CHOICE;
        };
    }

    private int moveSelection(CombatTuiState state, int delta, boolean inventoryMode) {
        state.clearStatusNotice();
        if (inventoryMode) {
            int slotCount = inventorySlotCount(state);
            int previousSelection = state.getSelectedItem();
            state.moveItem(delta, slotCount);
            feedback.selectionMoved(previousSelection != state.getSelectedItem());
        } else {
            state.moveAction(delta);
            feedback.selectionMoved(true);
        }
        return NO_CHOICE;
    }

    private int selectDigit(CombatTuiState state, int digit, boolean inventoryMode) {
        int firstChoice = inventoryMode ? INVENTORY_BACK_CODE : ACTION_FIRST_CODE;
        int lastChoice = inventoryMode ? inventorySlotCount(state) : ACTION_COUNT;

        if (digit < firstChoice || digit > lastChoice) {
            return NO_CHOICE;
        }

        state.clearStatusNotice();
        if (!inventoryMode) {
            state.setSelectedAction(digit - 1);
            feedback.renderRequested();
        }
        return digit;
    }

    private int confirmSelection(CombatTuiState state, boolean inventoryMode) {
        state.clearStatusNotice();
        if (!inventoryMode) {
            return state.getSelectedAction() + 1;
        }

        int slotCount = inventorySlotCount(state);
        int selectedItem = Math.min(state.getSelectedItem(), slotCount);
        return selectedItem < slotCount ? selectedItem + 1 : INVENTORY_BACK_CODE;
    }

    private int cancelSelection(CombatTuiState state, boolean inventoryMode) {
        if (!inventoryMode) {
            return NO_CHOICE;
        }
        state.clearStatusNotice();
        return INVENTORY_BACK_CODE;
    }

    private int inventorySlotCount(CombatTuiState state) {
        return state.getPlayer().getInventorySlots().size();
    }
}

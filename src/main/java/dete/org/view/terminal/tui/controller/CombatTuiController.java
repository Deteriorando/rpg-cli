package dete.org.view.terminal.tui.controller;

import dete.org.audio.SoundEffects;
import dete.org.core.dto.AttackResult;
import dete.org.core.entity.Entity;
import dete.org.core.entity.entities.Enemy;
import dete.org.core.entity.entities.Player;
import dete.org.core.inventory.Inventory.InventorySlot;
import dete.org.core.inventory.Item;
import dete.org.view.terminal.tui.history.CombatHistoryPresenter;
import dete.org.view.terminal.tui.input.CombatInputFeedback;
import dete.org.view.terminal.tui.input.CombatInputReader;
import dete.org.view.terminal.tui.render.CombatTuiRenderer;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.Mode;
import dete.org.view.terminal.tui.terminal.TerminalSession;

import java.util.List;
import java.util.function.Supplier;

/**
 * Coordena o ciclo de vida da TUI de combate.
 *
 * <p>O controlador é uma fachada: guarda o estado, liga o leitor de entrada
 * ao terminal e repassa os eventos de combate para o histórico e o desenho.
 * A leitura de teclas, os textos e as pausas ficam em classes próprias.</p>
 */
public final class CombatTuiController {

    private static CombatTuiController activeInstance;

    private final TerminalSession terminal;
    private final CombatTuiState state;
    private final CombatInputReader inputReader;
    private final CombatHistoryPresenter historyPresenter = new CombatHistoryPresenter();
    private final CombatTiming timing;

    private CombatTuiController(Player player, Enemy enemy) {
        this.terminal = new TerminalSession();
        this.state = new CombatTuiState(player, enemy);
        this.timing = new CombatTiming(terminal);
        this.inputReader = new CombatInputReader(terminal, new ControllerInputFeedback(), this::clearAndRender);
    }

    /**
     * Inicia a TUI de combate, se houver um terminal interativo.
     *
     * <p>Sem TTY, a instância ativa continua nula e os presenters seguem
     * pelo caminho de texto simples.</p>
     *
     * @param player jogador do combate
     * @param enemy  inimigo do combate
     */
    public static synchronized void startCombat(Player player, Enemy enemy) {
        endCombat();

        CombatTuiController controller = new CombatTuiController(player, enemy);
        controller.terminal.enterTui();

        if (!controller.terminal.isInteractiveTty()) {
            return;
        }

        activeInstance = controller;
        controller.render();
    }

    /** Encerra a TUI ativa, se houver. */
    public static synchronized void endCombat() {
        if (activeInstance != null) {
            activeInstance.terminal.close();
            activeInstance = null;
        }
    }

    /**
     * Devolve a TUI ativa.
     *
     * @return instância ativa, ou {@code null} quando não há TUI
     */
    public static synchronized CombatTuiController getActive() {
        return activeInstance;
    }

    /**
     * Informa se o jogo está usando o caminho de texto simples.
     *
     * @return {@code true} quando não há TUI ativa
     */
    public static synchronized boolean isClassicMode() {
        return activeInstance == null;
    }

    /**
     * Informa se a entrada terminou durante uma leitura interativa.
     *
     * @return {@code true} depois de EOF ou Ctrl+D
     */
    public boolean isEofReached() {
        return inputReader.isEndOfInput();
    }

    /** Redesenha a tela no terminal. */
    public void render() {
        terminal.paintFrame(buildFrame());
    }

    private void clearAndRender() {
        terminal.clearAndPaintFrame(buildFrame());
    }

    private String buildFrame() {
        TerminalSession.Size size = terminal.getCurrentSize();
        return CombatTuiRenderer.render(state, size.columns(), size.rows(), terminal.isInteractiveTty());
    }

    /**
     * Atualiza a rodada mostrada na tela.
     *
     * @param round número da rodada
     */
    public void onRoundStart(int round) {
        state.setRound(round);
    }

    /** Mostra o pedido de decisão do jogador. */
    public void onPlayerDecisionPrompt() {
        state.setMode(Mode.ACTION_SELECT);
        render();
    }

    /**
     * Mostra a mochila para escolha de item.
     *
     * @param player jogador dono da mochila
     */
    public void onInventoryPrompt(Player player) {
        List<InventorySlot> slots = player.getInventorySlots();
        state.resetItemSelection(slots.size());
        state.setMode(Mode.INVENTORY_SELECT);
        render();
    }

    /** Mostra o início do turno do inimigo. */
    public void onEnemyTurnStart() {
        state.setMode(Mode.ENEMY_TURN);
        render();
        timing.pause(CombatTiming.ENEMY_TURN_PAUSE_MILLISECONDS);
    }

    /**
     * Registra um ataque e redesenha a tela.
     *
     * @param result   resultado do ataque
     * @param attacker quem atacou
     */
    public void onAttack(AttackResult result, Entity attacker) {
        historyPresenter.registerAttack(state, result, attacker);
        render();
        timing.pause(CombatTiming.ATTACK_PAUSE_MILLISECONDS);
    }

    /**
     * Registra uma defesa e redesenha a tela.
     *
     * @param entity quem entrou em defesa
     */
    public void onDefense(Entity entity) {
        historyPresenter.registerDefense(state, entity);
        render();
        timing.pause(CombatTiming.DEFENSE_PAUSE_MILLISECONDS);
    }

    /**
     * Registra uma regeneração de inimigo e redesenha a tela.
     *
     * @param enemy    inimigo que regenerou
     * @param healed   vida recuperada
     * @param critical se a regeneração usou o multiplicador
     */
    public void onEnemyRegeneration(Enemy enemy, double healed, boolean critical) {
        historyPresenter.registerEnemyRegeneration(state, enemy, healed, critical);
        render();
        timing.pause(CombatTiming.REGENERATION_PAUSE_MILLISECONDS);
    }

    /** Registra uma ação inválida e redesenha a tela. */
    public void onInvalidAction() {
        historyPresenter.registerInvalidAction(state);
        render();
        timing.pause(CombatTiming.INVALID_ACTION_PAUSE_MILLISECONDS);
    }

    /** Avisa que não há itens para usar. */
    public void onNoItemsToUse() {
        state.setStatusNotice("Voce nao tem itens para usar.", true);
        render();
    }

    /** Avisa que o item escolhido é inválido. */
    public void onInvalidItem() {
        state.setStatusNotice("Item invalido!", true);
        render();
    }

    /**
     * Registra um item usado no histórico.
     *
     * @param item item usado
     */
    public void onItemUsed(Item item) {
        historyPresenter.registerItemUsed(state, item);
        state.clampItemSelection(state.getPlayer().getInventorySlots().size());
    }

    /**
     * Mostra a vitória e espera a confirmação do jogador.
     *
     * @param rounds rodadas jogadas
     */
    public void onVictory(int rounds) {
        state.setFinalRounds(rounds);
        state.setMode(Mode.VICTORY);
        state.addHistory(rounds, "Vitoria! " + state.getEnemy().getName() + " foi derrotado.", CombatTuiState.EventKind.HEAL);
        render();
        inputReader.waitForExitConfirmation();
    }

    /** Mostra a derrota e espera a confirmação do jogador. */
    public void onDefeat() {
        state.setFinalRounds(state.getRound());
        state.setMode(Mode.DEFEAT);
        state.addHistory(state.getRound(), "Derrota! Voce caiu em combate.", CombatTuiState.EventKind.CRITICAL_ENEMY);
        render();
        inputReader.waitForExitConfirmation();
    }

    /**
     * Lê a escolha numérica no contexto atual da TUI.
     *
     * @param plainInputReader leitura usada quando não há TTY
     * @return código escolhido
     */
    public int readChoiceCode(Supplier<Integer> plainInputReader) {
        return inputReader.readChoice(state, plainInputReader);
    }

    private final class ControllerInputFeedback implements CombatInputFeedback {

        @Override
        public void selectionMoved(boolean changed) {
            if (changed) {
                SoundEffects.play(SoundEffects.Cue.MOVE_SELECTION);
            }
            render();
        }

        @Override
        public void renderRequested() {
            render();
        }

        @Override
        public void confirmationRequested() {
            SoundEffects.play(SoundEffects.Cue.CONFIRM);
        }
    }
}

package dete.org.view.terminal.tui.state;

import dete.org.core.entity.entities.Enemy;
import dete.org.core.entity.entities.Player;

import java.util.List;

/**
 * Estado vivo da interface TUI durante uma partida de combate.
 *
 * <p>É a fachada do estado: guarda o jogador, o inimigo, a rodada e o modo,
 * e delega a seleção, o histórico e o aviso para classes próprias. A tela
 * inteira roda na mesma thread, então não há sincronização.</p>
 */
public final class CombatTuiState {

    /** Telas possíveis durante o combate. */
    public enum Mode {
        ACTION_SELECT,
        INVENTORY_SELECT,
        ENEMY_TURN,
        VICTORY,
        DEFEAT
    }

    /** Tipos de evento do histórico, usados para escolher a cor. */
    public enum EventKind {
        CRITICAL_ENEMY,
        ENEMY_NORMAL,
        PLAYER_CRITICAL,
        PLAYER_NORMAL,
        DEFENSE,
        HEAL,
        INFO
    }

    /**
     * Uma linha do histórico.
     *
     * @param round   rodada em que o evento aconteceu
     * @param message texto do evento
     * @param kind    tipo do evento
     */
    public record HistoryEntry(int round, String message, EventKind kind) {}

    private final Player player;
    private final Enemy enemy;
    private final CombatSelection selection = new CombatSelection();
    private final CombatHistory history = new CombatHistory();
    private final CombatNotice notice = new CombatNotice();

    private int round = 1;
    private Mode mode = Mode.ACTION_SELECT;
    private int finalRounds = 1;

    /**
     * Cria o estado da TUI.
     *
     * @param player jogador do combate
     * @param enemy  inimigo do combate
     */
    public CombatTuiState(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    /**
     * Devolve o jogador do combate.
     *
     * @return jogador
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Devolve o inimigo do combate.
     *
     * @return inimigo
     */
    public Enemy getEnemy() {
        return enemy;
    }

    /**
     * Devolve a rodada atual.
     *
     * @return rodada, no mínimo 1
     */
    public int getRound() {
        return round;
    }

    /**
     * Define a rodada atual.
     *
     * @param round número da rodada
     */
    public void setRound(int round) {
        this.round = Math.max(1, round);
    }

    /**
     * Devolve a tela atual.
     *
     * @return modo atual
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Define a tela atual.
     *
     * @param mode novo modo
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * Devolve o índice da ação selecionada.
     *
     * @return índice entre 0 e 2
     */
    public int getSelectedAction() {
        return selection.getSelectedAction();
    }

    /**
     * Define a ação selecionada.
     *
     * @param index índice da ação
     */
    public void setSelectedAction(int index) {
        selection.setSelectedAction(index);
    }

    /**
     * Move a seleção de ação.
     *
     * @param delta quantidade de posições a andar
     */
    public void moveAction(int delta) {
        selection.moveAction(delta);
    }

    /**
     * Devolve o índice do item selecionado.
     *
     * @return índice do item; o último índice representa o botão Voltar
     */
    public int getSelectedItem() {
        return selection.getSelectedItem();
    }

    /**
     * Volta a seleção de item para o primeiro item.
     *
     * @param slotCount quantidade de pilhas de itens
     */
    public void resetItemSelection(int slotCount) {
        selection.resetItemSelection(slotCount);
    }

    /**
     * Move a seleção de item, incluindo o botão Voltar no ciclo.
     *
     * @param delta     quantidade de posições a andar
     * @param slotCount quantidade de pilhas de itens
     */
    public void moveItem(int delta, int slotCount) {
        selection.moveItem(delta, slotCount);
    }

    /**
     * Corrige a seleção de item quando a mochila encolheu.
     *
     * @param slotCount quantidade atual de pilhas de itens
     */
    public void clampItemSelection(int slotCount) {
        selection.clampItemSelection(slotCount);
    }

    /**
     * Devolve o aviso atual do painel de decisão.
     *
     * @return texto do aviso, ou {@code null}
     */
    public String getStatusNotice() {
        return notice.getMessage();
    }

    /**
     * Informa se o aviso é um alerta.
     *
     * @return {@code true} para avisos de erro
     */
    public boolean isNoticeAlert() {
        return notice.isAlert();
    }

    /**
     * Define o aviso exibido no painel de decisão.
     *
     * @param message texto do aviso
     * @param alert   se o aviso deve aparecer como alerta
     */
    public void setStatusNotice(String message, boolean alert) {
        notice.set(message, alert);
    }

    /** Remove o aviso atual. */
    public void clearStatusNotice() {
        notice.clear();
    }

    /**
     * Devolve a quantidade de rodadas exibida no fim do combate.
     *
     * @return rodadas jogadas, no mínimo 1
     */
    public int getFinalRounds() {
        return finalRounds;
    }

    /**
     * Define a quantidade de rodadas exibida no fim do combate.
     *
     * @param finalRounds rodadas jogadas
     */
    public void setFinalRounds(int finalRounds) {
        this.finalRounds = Math.max(1, finalRounds);
    }

    /**
     * Adiciona um evento no começo do histórico.
     *
     * @param eventRound rodada em que o evento aconteceu
     * @param message    texto do evento
     * @param kind       tipo do evento
     */
    public void addHistory(int eventRound, String message, EventKind kind) {
        history.add(eventRound, message, kind);
    }

    /**
     * Devolve uma cópia do histórico, do evento mais recente para o mais
     * antigo.
     *
     * @return lista imutável de eventos
     */
    public List<HistoryEntry> getHistorySnapshot() {
        return history.snapshot();
    }
}

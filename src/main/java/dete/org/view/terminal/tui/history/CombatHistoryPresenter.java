package dete.org.view.terminal.tui.history;

import dete.org.core.dto.AttackResult;
import dete.org.core.entity.Entity;
import dete.org.core.entity.entities.Enemy;
import dete.org.core.entity.entities.Player;
import dete.org.core.inventory.Item;
import dete.org.view.terminal.tui.state.CombatTuiState;
import dete.org.view.terminal.tui.state.CombatTuiState.EventKind;

/**
 * Escreve no histórico da TUI o que aconteceu no combate.
 *
 * <p>Concentra os textos dos eventos. O controlador só informa o que
 * aconteceu; esta classe decide como isso vira uma linha do histórico.</p>
 */
public final class CombatHistoryPresenter {

    /**
     * Registra um ataque no histórico.
     *
     * @param state    estado da TUI
     * @param result   resultado do ataque
     * @param attacker quem atacou
     */
    public void registerAttack(CombatTuiState state, AttackResult result, Entity attacker) {
        int damage = (int) result.damage();
        String criticalSuffix = result.critical() ? " (Critico)" : "";

        if (attacker instanceof Player) {
            state.addHistory(state.getRound(),
                    "Voce causou " + damage + " de dano." + criticalSuffix,
                    result.critical() ? EventKind.PLAYER_CRITICAL : EventKind.PLAYER_NORMAL);
        } else {
            state.addHistory(state.getRound(),
                    safeName(attacker) + " causou " + damage + " de dano." + criticalSuffix,
                    result.critical() ? EventKind.CRITICAL_ENEMY : EventKind.ENEMY_NORMAL);
        }
        state.clearStatusNotice();
    }

    /**
     * Registra uma defesa no histórico.
     *
     * @param state  estado da TUI
     * @param entity quem entrou em defesa
     */
    public void registerDefense(CombatTuiState state, Entity entity) {
        String message = entity instanceof Player
                ? "Voce entrou em defesa."
                : safeName(entity) + " entrou em defesa.";
        state.addHistory(state.getRound(), message, EventKind.DEFENSE);
        state.clearStatusNotice();
    }

    /**
     * Registra uma regeneração de inimigo no histórico.
     *
     * @param state    estado da TUI
     * @param enemy    inimigo que regenerou
     * @param healed   vida efetivamente recuperada
     * @param critical se a regeneração usou o multiplicador
     */
    public void registerEnemyRegeneration(CombatTuiState state,
                                          Enemy enemy,
                                          double healed,
                                          boolean critical) {
        String criticalSuffix = critical ? " (Critico)" : "";
        state.addHistory(state.getRound(),
                safeName(enemy) + " regenerou " + (int) healed + " de vida." + criticalSuffix,
                EventKind.HEAL);
    }

    /**
     * Registra um item usado no histórico.
     *
     * @param state estado da TUI
     * @param item  item usado
     */
    public void registerItemUsed(CombatTuiState state, Item item) {
        state.addHistory(state.getRound(), "Voce usou " + item.getName() + ".", EventKind.HEAL);
        state.clearStatusNotice();
    }

    /**
     * Registra uma ação inválida e deixa o aviso na tela.
     *
     * @param state estado da TUI
     */
    public void registerInvalidAction(CombatTuiState state) {
        String message = "Opcao invalida! Voce perdeu a acao.";
        state.addHistory(state.getRound(), message, EventKind.INFO);
        state.setStatusNotice(message, true);
    }

    private String safeName(Entity entity) {
        return entity.getName() != null ? entity.getName() : "Inimigo";
    }
}

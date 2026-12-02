package dete.org.view.terminal.tui.state;

import dete.org.view.terminal.tui.state.CombatTuiState.EventKind;
import dete.org.view.terminal.tui.state.CombatTuiState.HistoryEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Histórico de eventos exibido na TUI de combate.
 *
 * <p>Mantém as entradas mais recentes primeiro e limita o tamanho para a tela
 * não crescer sem controle.</p>
 */
public final class CombatHistory {

    /** Quantidade máxima de eventos guardados. */
    private static final int MAXIMUM_ENTRIES = 50;

    private final List<HistoryEntry> entries = new ArrayList<>();

    /**
     * Adiciona um evento no começo do histórico.
     *
     * @param round   rodada em que o evento aconteceu
     * @param message texto do evento
     * @param kind    tipo do evento, usado para escolher a cor
     */
    public void add(int round, String message, EventKind kind) {
        entries.addFirst(new HistoryEntry(round, message, kind));
        if (entries.size() > MAXIMUM_ENTRIES) {
            entries.removeLast();
        }
    }

    /**
     * Devolve uma cópia do histórico, do evento mais recente para o mais
     * antigo.
     *
     * @return lista imutável de eventos
     */
    public List<HistoryEntry> snapshot() {
        return List.copyOf(entries);
    }
}

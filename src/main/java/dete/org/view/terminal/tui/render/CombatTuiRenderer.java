package dete.org.view.terminal.tui.render;

import dete.org.view.terminal.tui.state.CombatTuiState;

import java.util.List;

/**
 * Desenha a tela de combate.
 *
 * <p>O renderer só orquestra: calcula o layout, pede as linhas ao compositor
 * e entrega o texto ao montador. Cada uma dessas etapas fica em uma classe
 * própria.</p>
 */
public final class CombatTuiRenderer {

    private CombatTuiRenderer() {}

    /**
     * Renderiza um quadro da TUI de combate.
     *
     * @param state               estado atual do combate
     * @param terminalColumns     largura do terminal
     * @param terminalRows        altura do terminal
     * @param interactiveTerminal se o destino é um terminal interativo
     * @return texto completo da tela
     */
    public static String render(CombatTuiState state,
                                int terminalColumns,
                                int terminalRows,
                                boolean interactiveTerminal) {
        CombatLayoutPlan plan = CombatLayout.plan(terminalColumns, terminalRows);

        if (plan.ultraCompact()) {
            return CombatCompactRenderer.render(state, plan, interactiveTerminal);
        }

        List<String> frameLines = CombatScreenComposer.compose(state, plan);
        if (frameLines.size() > plan.rows()) {
            return CombatCompactRenderer.render(state, plan, interactiveTerminal);
        }

        return CombatFrameAssembler.assemble(frameLines, plan, interactiveTerminal);
    }
}

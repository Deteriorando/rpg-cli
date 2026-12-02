package dete.org.view.terminal.tui.render;

/**
 * Medidas e decisões de layout de um quadro da TUI de combate.
 *
 * <p>É um valor imutável: o layout é calculado uma vez e passado para quem
 * monta a tela. Nenhum painel precisa recalcular margens ou breakpoints.</p>
 *
 * @param columns           largura segura do terminal
 * @param rows              altura segura do terminal
 * @param frameWidth        largura do quadro externo
 * @param leftMargin        margem esquerda para centralizar o quadro
 * @param rightMargin       margem direita para completar a largura
 * @param innerWidth        largura interna do quadro
 * @param sideBySideMiddle  se histórico e jogador ficam lado a lado
 * @param showPortrait      se o retrato do inimigo aparece
 * @param looseSpacing      se há linhas em branco entre as seções
 * @param compactStats      se os atributos do inimigo usam a versão compacta
 * @param middleInnerRows   linhas internas do bloco do meio
 * @param decisionInnerRows linhas internas do painel de decisão
 * @param ultraCompact      se o terminal é pequeno demais para o quadro normal
 */
public record CombatLayoutPlan(
        int columns,
        int rows,
        int frameWidth,
        int leftMargin,
        int rightMargin,
        int innerWidth,
        boolean sideBySideMiddle,
        boolean showPortrait,
        boolean looseSpacing,
        boolean compactStats,
        int middleInnerRows,
        int decisionInnerRows,
        boolean ultraCompact
) {
    /**
     * Devolve uma cópia deste layout sem margens horizontais.
     *
     * <p>O modo compacto ocupa a largura inteira do terminal.</p>
     *
     * @return layout com margens esquerda e direita zeradas
     */
    public CombatLayoutPlan withoutHorizontalMargins() {
        return new CombatLayoutPlan(
                columns, rows, frameWidth, 0, 0, innerWidth,
                sideBySideMiddle, showPortrait, looseSpacing, compactStats,
                middleInnerRows, decisionInnerRows, ultraCompact
        );
    }
}

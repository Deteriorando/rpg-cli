package dete.org.view.terminal.tui.render;

/**
 * Decide as medidas do quadro da TUI de combate.
 *
 * <p>Concentra os breakpoints de largura e altura que antes ficavam
 * espalhados pelo renderer. A saída é um {@link CombatLayoutPlan} imutável.</p>
 */
public final class CombatLayout {

    /** Abaixo desta largura, a tela usa o modo ultracompacto. */
    private static final int ULTRA_COMPACT_MAXIMUM_COLUMNS = 63;

    /** Abaixo desta altura, a tela usa o modo ultracompacto. */
    private static final int ULTRA_COMPACT_MAXIMUM_ROWS = 17;

    /** A partir desta largura, o quadro é centralizado com margens. */
    private static final int CENTERED_FRAME_MINIMUM_COLUMNS = 80;

    /** Largura máxima do quadro, mesmo em terminais muito largos. */
    private static final int MAXIMUM_FRAME_WIDTH = 118;

    /** Largura interna mínima para histórico e jogador ficarem lado a lado. */
    private static final int SIDE_BY_SIDE_MINIMUM_INNER_WIDTH = 70;

    /** Largura interna mínima para caber o retrato do inimigo. */
    private static final int PORTRAIT_MINIMUM_INNER_WIDTH = 82;

    /** Altura mínima para caber o retrato do inimigo. */
    private static final int PORTRAIT_MINIMUM_ROWS = 29;

    /** Altura a partir da qual as seções ganham linhas em branco. */
    private static final int LOOSE_SPACING_MINIMUM_ROWS = 34;

    /** Abaixo desta altura, os atributos do inimigo ficam compactos. */
    private static final int COMPACT_STATS_MAXIMUM_ROWS = 25;

    /** Altura a partir da qual o painel de decisão ganha mais linhas. */
    private static final int TALL_DECISION_MINIMUM_ROWS = 26;

    /** Largura de borda e espaçamento interno descontada do quadro. */
    private static final int FRAME_INNER_HORIZONTAL_BORDER = 4;

    private CombatLayout() {}

    /**
     * Calcula o layout para o tamanho atual do terminal.
     *
     * @param terminalColumns largura do terminal
     * @param terminalRows    altura do terminal
     * @return medidas e decisões do quadro
     */
    public static CombatLayoutPlan plan(int terminalColumns, int terminalRows) {
        int safeColumns = Math.max(1, terminalColumns);
        int safeRows = Math.max(1, terminalRows);

        if (safeColumns <= ULTRA_COMPACT_MAXIMUM_COLUMNS || safeRows <= ULTRA_COMPACT_MAXIMUM_ROWS) {
            return ultraCompactPlan(safeColumns, safeRows);
        }

        int frameWidth;
        int leftMargin;
        if (safeColumns >= CENTERED_FRAME_MINIMUM_COLUMNS) {
            frameWidth = Math.min(safeColumns - 2, MAXIMUM_FRAME_WIDTH);
            leftMargin = (safeColumns - frameWidth) / 2;
        } else {
            frameWidth = safeColumns;
            leftMargin = 0;
        }

        int rightMargin = Math.max(0, safeColumns - frameWidth - leftMargin);
        int innerWidth = frameWidth - FRAME_INNER_HORIZONTAL_BORDER;
        boolean sideBySideMiddle = innerWidth >= SIDE_BY_SIDE_MINIMUM_INNER_WIDTH;

        return new CombatLayoutPlan(
                safeColumns,
                safeRows,
                frameWidth,
                leftMargin,
                rightMargin,
                innerWidth,
                sideBySideMiddle,
                shouldShowPortrait(innerWidth, safeRows),
                safeRows >= LOOSE_SPACING_MINIMUM_ROWS,
                safeRows <= COMPACT_STATS_MAXIMUM_ROWS,
                middleInnerRows(sideBySideMiddle, safeRows),
                safeRows >= TALL_DECISION_MINIMUM_ROWS ? 5 : 3,
                false
        );
    }

    private static CombatLayoutPlan ultraCompactPlan(int columns, int rows) {
        return new CombatLayoutPlan(
                columns, rows, 0, 0, 0, 0,
                false, false, false, false, 0, 0, true
        );
    }

    private static boolean shouldShowPortrait(int innerWidth, int rows) {
        return innerWidth - FRAME_INNER_HORIZONTAL_BORDER >= PORTRAIT_MINIMUM_INNER_WIDTH
                && rows >= PORTRAIT_MINIMUM_ROWS;
    }

    private static int middleInnerRows(boolean sideBySideMiddle, int rows) {
        if (!sideBySideMiddle) {
            if (rows >= 32) {
                return 5;
            }
            return rows >= 26 ? 4 : 3;
        }
        if (rows >= 34) {
            return 7;
        }
        return rows >= 26 ? 5 : 4;
    }
}

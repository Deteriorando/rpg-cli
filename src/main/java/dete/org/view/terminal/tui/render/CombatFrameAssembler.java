package dete.org.view.terminal.tui.render;

import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;

import java.util.List;

/**
 * Junta as linhas do quadro em um único texto de tela.
 *
 * <p>Aplica margens, centralização vertical e quebras de linha. Não decide
 * conteúdo: recebe as linhas prontas do {@link CombatScreenComposer}.</p>
 */
public final class CombatFrameAssembler {

    private CombatFrameAssembler() {}

    /**
     * Monta o texto final que será enviado ao terminal.
     *
     * @param frameLines          linhas do quadro, de cima para baixo
     * @param plan                medidas do layout
     * @param interactiveTerminal se o destino é um terminal interativo
     * @return texto completo da tela
     */
    public static String assemble(List<String> frameLines, CombatLayoutPlan plan, boolean interactiveTerminal) {
        StringBuilder output = new StringBuilder(frameLines.size() * (plan.columns() + 32));
        String lineBreak = interactiveTerminal ? "\r\n" : System.lineSeparator();

        int topPadding = topPadding(plan, frameLines.size(), interactiveTerminal);
        int bottomPadding = interactiveTerminal ? Math.max(0, plan.rows() - topPadding - frameLines.size()) : 0;

        appendTopPadding(output, lineBreak, plan, topPadding);
        appendFrameLines(output, lineBreak, frameLines, plan, interactiveTerminal, bottomPadding);
        appendBottomPadding(output, lineBreak, plan, bottomPadding, interactiveTerminal);

        return output.toString();
    }

    private static int topPadding(CombatLayoutPlan plan, int frameLineCount, boolean interactiveTerminal) {
        if (!interactiveTerminal || plan.rows() <= frameLineCount) {
            return 0;
        }
        return Math.min(2, (plan.rows() - frameLineCount) / 2);
    }

    private static void appendTopPadding(StringBuilder output,
                                         String lineBreak,
                                         CombatLayoutPlan plan,
                                         int topPadding) {
        for (int paddingIndex = 0; paddingIndex < topPadding; paddingIndex++) {
            output.append(CombatPanelFrame.blankLine(plan.columns(), AnsiStyle.BG_OUTER)).append(lineBreak);
        }
    }

    private static void appendFrameLines(StringBuilder output,
                                         String lineBreak,
                                         List<String> frameLines,
                                         CombatLayoutPlan plan,
                                         boolean interactiveTerminal,
                                         int bottomPadding) {
        for (int lineIndex = 0; lineIndex < frameLines.size(); lineIndex++) {
            appendOneLine(output, frameLines.get(lineIndex), plan, interactiveTerminal);

            boolean hasFollowingLine = lineIndex < frameLines.size() - 1;
            if (hasFollowingLine || bottomPadding > 0) {
                output.append(lineBreak);
            }
        }
    }

    private static void appendOneLine(StringBuilder output,
                                      String line,
                                      CombatLayoutPlan plan,
                                      boolean interactiveTerminal) {
        boolean hasHorizontalMargin = plan.leftMargin() > 0 || plan.rightMargin() > 0;
        if (!interactiveTerminal && !hasHorizontalMargin) {
            output.append(line);
            return;
        }

        LineBuilder leftMargin = new LineBuilder();
        leftMargin.appendSpaces(plan.leftMargin(), AnsiStyle.BG_OUTER);
        output.append(leftMargin.finish());
        output.append(line);

        if (interactiveTerminal && plan.rightMargin() > 0) {
            LineBuilder rightMargin = new LineBuilder();
            rightMargin.appendSpaces(plan.rightMargin(), AnsiStyle.BG_OUTER);
            output.append(rightMargin.finish());
        }
    }

    private static void appendBottomPadding(StringBuilder output,
                                            String lineBreak,
                                            CombatLayoutPlan plan,
                                            int bottomPadding,
                                            boolean interactiveTerminal) {
        if (!interactiveTerminal) {
            return;
        }
        for (int paddingIndex = 0; paddingIndex < bottomPadding; paddingIndex++) {
            output.append(CombatPanelFrame.blankLine(plan.columns(), AnsiStyle.BG_OUTER));
            if (paddingIndex < bottomPadding - 1) {
                output.append(lineBreak);
            }
        }
    }
}

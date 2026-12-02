package dete.org.view.terminal.tui.decision;

import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;
import dete.org.view.terminal.tui.style.AnsiStyle.Rgb;
import dete.org.view.terminal.tui.panel.CombatPanelFrame;

import java.util.List;

import static dete.org.view.terminal.tui.style.AnsiStyle.*;

/**
 * Peças compartilhadas pelas telas do painel de decisão: linha de título,
 * botões, atalhos e linhas de respiro.
 *
 * <p>Concentra o que se repetia em todas as telas, para que cada tela
 * descreva apenas o que ela mostra.</p>
 */
public final class DecisionPanelParts {

    /** Espaços entre dois botões na mesma linha. */
    public static final int BUTTON_GAP_WIDTH = 2;

    private static final String ROW_INDENT = "  ";

    /** Altura mínima do painel para incluir linhas em branco entre as seções. */
    private static final int MINIMUM_PANEL_ROWS_FOR_SPACER_ROWS = 5;

    /**
     * Cores de um botão.
     *
     * @param activeBackground   fundo quando o botão está selecionado
     * @param inactiveBackground fundo quando o botão não está selecionado
     * @param shortcutColor      cor do atalho entre colchetes, como {@code [1]}
     */
    public record ButtonColors(Rgb activeBackground, Rgb inactiveBackground, Rgb shortcutColor) {}

    public static final ButtonColors ATTACK_BUTTON_COLORS =
            new ButtonColors(BG_BTN_ATTACK_ACTIVE, BG_BTN_ATTACK_INACTIVE, FG_SALMON);
    public static final ButtonColors DEFEND_BUTTON_COLORS =
            new ButtonColors(BG_BTN_DEFEND_ACTIVE, BG_BTN_DEFEND_INACTIVE, FG_ARMOR);
    public static final ButtonColors ITEM_BUTTON_COLORS =
            new ButtonColors(BG_BTN_ITEM_ACTIVE, BG_BTN_ITEM_INACTIVE, FG_PURPLE);
    public static final ButtonColors BACK_BUTTON_COLORS =
            new ButtonColors(BG_BTN_BACK_ACTIVE, BG_BTN_BACK_INACTIVE, FG_WHITE);
    public static final ButtonColors VICTORY_BUTTON_COLORS =
            new ButtonColors(BG_BTN_DEFEND_ACTIVE, BG_BTN_BACK_INACTIVE, FG_GREEN);
    public static final ButtonColors DEFEAT_BUTTON_COLORS =
            new ButtonColors(BG_BTN_ATTACK_ACTIVE, BG_BTN_BACK_INACTIVE, FG_GOLD);

    private DecisionPanelParts() {}

    /**
     * Monta a linha de título do painel. Se houver um aviso e sobrar espaço,
     * ele aparece alinhado à direita, na mesma linha.
     *
     * @param contentWidth               largura do conteúdo do painel
     * @param promptText                 texto do título
     * @param promptColor                cor do título
     * @param noticeText                 aviso opcional (pode ser {@code null} ou vazio)
     * @param noticeColor                cor do aviso
     * @param minimumSpareWidthForNotice folga mínima de largura, além do título, para exibir o aviso
     * @return linha pronta, já completada até a largura do painel
     */
    public static String buildPromptRow(int contentWidth,
                                        String promptText,
                                        Rgb promptColor,
                                        String noticeText,
                                        Rgb noticeColor,
                                        int minimumSpareWidthForNotice) {
        boolean hasNotice = noticeText != null && !noticeText.isEmpty();
        boolean noticeFits = hasNotice && contentWidth > promptText.length() + minimumSpareWidthForNotice;

        LineBuilder rowBuilder = new LineBuilder();
        if (noticeFits) {
            String visibleNotice = truncatePlain(noticeText, contentWidth - promptText.length() - 4);
            int gapWidth = Math.max(2, contentWidth - promptText.length() - visibleNotice.length() - 2);

            rowBuilder.append(promptText, promptColor, BG_PANEL);
            rowBuilder.appendSpaces(gapWidth, BG_PANEL);
            rowBuilder.append(visibleNotice, noticeColor, BG_PANEL);
        } else {
            rowBuilder.append(truncatePlain(promptText, contentWidth - 1), promptColor, BG_PANEL);
        }

        return finishRow(rowBuilder, contentWidth);
    }

    /**
     * Desenha um botão: marcador de seleção, atalho colorido e texto, com
     * a largura exata pedida.
     *
     * @param rowBuilder  linha que recebe o botão
     * @param isSelected  se o botão está selecionado
     * @param buttonLabel texto do botão, opcionalmente começando por um atalho como {@code [1]}
     * @param buttonWidth largura total do botão
     * @param colors      cores do botão
     */
    public static void appendButton(LineBuilder rowBuilder,
                                    boolean isSelected,
                                    String buttonLabel,
                                    int buttonWidth,
                                    ButtonColors colors) {
        Rgb backgroundColor = isSelected ? colors.activeBackground() : colors.inactiveBackground();
        String selectionMarker = isSelected ? " > " : "   ";

        String visibleLabel = truncatePlain(buttonLabel, buttonWidth - selectionMarker.length());
        int shortcutLength = visibleLabel.startsWith("[") ? visibleLabel.indexOf(']') + 1 : 0;
        int trailingSpaceWidth = buttonWidth - selectionMarker.length() - visibleLabel.length();

        rowBuilder.append(selectionMarker, FG_WHITE, backgroundColor);
        rowBuilder.append(visibleLabel.substring(0, shortcutLength), colors.shortcutColor(), backgroundColor);
        rowBuilder.append(visibleLabel.substring(shortcutLength), FG_WHITE, backgroundColor);
        rowBuilder.appendSpaces(trailingSpaceWidth, backgroundColor);
    }

    /**
     * Adiciona um atalho à linha: a tecla em destaque e a descrição
     * esmaecida ao lado.
     */
    public static void appendShortcutHint(LineBuilder rowBuilder, String keyText, String descriptionText) {
        rowBuilder.append(keyText, FG_CYAN, BG_PANEL);
        rowBuilder.append(descriptionText, FG_DIM, BG_PANEL);
    }

    /**
     * Começa uma linha com o recuo padrão do painel.
     */
    public static LineBuilder startIndentedRow() {
        return new LineBuilder().append(ROW_INDENT, null, BG_PANEL);
    }

    /**
     * Completa a linha com espaços até a largura do painel e a finaliza.
     */
    public static String finishRow(LineBuilder rowBuilder, int contentWidth) {
        rowBuilder.padTo(contentWidth, BG_PANEL);
        return rowBuilder.finish();
    }

    /**
     * Adiciona uma linha em branco de respiro, mas só se o painel for alto
     * o bastante.
     */
    public static void addSpacerRowIfPanelIsTall(List<String> rows, int contentWidth, int panelRows) {
        if (panelRows >= MINIMUM_PANEL_ROWS_FOR_SPACER_ROWS) {
            rows.add(CombatPanelFrame.blankLine(contentWidth, BG_PANEL));
        }
    }

    /**
     * Preenche com linhas em branco até o painel atingir a altura pedida.
     */
    public static void fillWithBlankRows(List<String> rows, int contentWidth, int panelRows) {
        while (rows.size() < panelRows) {
            rows.add(CombatPanelFrame.blankLine(contentWidth, BG_PANEL));
        }
    }
}

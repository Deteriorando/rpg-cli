package dete.org.view.terminal.tui.panel;

import dete.org.core.entity.entities.Player;
import dete.org.view.terminal.tui.style.AnsiStyle;
import dete.org.view.terminal.tui.style.AnsiStyle.LineBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Monta as linhas do painel do jogador.
 */
public final class CombatPlayerPanel {

    /** Altura a partir da qual há linha em branco antes do nome. */
    private static final int SPACED_NAME_MINIMUM_ROWS = 6;

    /** Altura a partir da qual há linha em branco antes da vida. */
    private static final int SPACED_LIFE_MINIMUM_ROWS = 5;

    /** Largura interna máxima da barra de vida. */
    private static final int MAXIMUM_LIFE_BAR_WIDTH = 20;

    /** Largura abaixo da qual os rótulos de atributos ficam mais curtos. */
    private static final int COMPACT_STATS_MAXIMUM_WIDTH = 37;

    private CombatPlayerPanel() {}

    /**
     * Monta as linhas do painel do jogador.
     *
     * @param player    jogador exibido
     * @param width     largura interna do painel
     * @param totalRows altura do painel
     * @return linhas na ordem em que aparecem
     */
    public static List<String> buildRows(Player player, int width, int totalRows) {
        List<String> rows = new ArrayList<>(totalRows);

        if (totalRows >= SPACED_NAME_MINIMUM_ROWS) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PLAYER));
        }
        rows.add(buildNameRow(player, width));

        if (totalRows >= SPACED_LIFE_MINIMUM_ROWS) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PLAYER));
        }
        rows.add(buildLifeRow(player, width));

        if (totalRows >= SPACED_NAME_MINIMUM_ROWS) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PLAYER));
        }
        rows.add(buildStatsRow(player, width));

        while (rows.size() < totalRows) {
            rows.add(CombatPanelFrame.blankLine(width, AnsiStyle.BG_PLAYER));
        }
        return rows;
    }

    private static String buildNameRow(Player player, int width) {
        String playerName = CombatEntityFormatting.safeName(player.getName(), "Jogador");
        String playerClass = player.getEntityClass().getName();
        String title = playerName + " / " + playerClass;

        LineBuilder nameRow = new LineBuilder();
        nameRow.append("  " + AnsiStyle.truncatePlain(title, Math.max(6, width - 3)),
                AnsiStyle.FG_CYAN, AnsiStyle.BG_PLAYER);
        nameRow.padTo(width, AnsiStyle.BG_PLAYER);
        return nameRow.finish();
    }

    private static String buildLifeRow(Player player, int width) {
        String lifeText = CombatEntityFormatting.displayLife(player)
                + " / " + (int) Math.round(player.getLife().getMaxValue());

        LineBuilder lifeRow = new LineBuilder();
        lifeRow.append("  VIDA  ", AnsiStyle.FG_MUTED, AnsiStyle.BG_PLAYER);

        int fixedWidth = 2 + 6 + 2 + 1 + lifeText.length() + 2;
        int barWidth = Math.clamp(width - fixedWidth, 1, MAXIMUM_LIFE_BAR_WIDTH);
        CombatHpBar.append(lifeRow, player.getLife().getValue(), player.getLife().getMaxValue(),
                barWidth, AnsiStyle.FG_GREEN, AnsiStyle.BG_PLAYER);

        lifeRow.append(" " + lifeText, AnsiStyle.FG_WHITE, AnsiStyle.BG_PLAYER);
        lifeRow.padTo(width, AnsiStyle.BG_PLAYER);
        return lifeRow.finish();
    }

    private static String buildStatsRow(Player player, int width) {
        String damageText = CombatEntityFormatting.formatNumber(player.getDamage().getValue());
        String multiplierText = "x" + CombatEntityFormatting.formatNumber(player.getMultiplier().getValue());
        String effectText = CombatEntityFormatting.formatEffect(player);

        String multiplierLabel = width < COMPACT_STATS_MAXIMUM_WIDTH ? " MULT " : "   MULT ";
        String effectLabel = width < COMPACT_STATS_MAXIMUM_WIDTH ? " EFEITO " : "   EFEITO ";

        LineBuilder statsRow = new LineBuilder();
        statsRow.append("  DANO ", AnsiStyle.FG_MUTED, AnsiStyle.BG_PLAYER);
        statsRow.append(damageText, AnsiStyle.FG_WHITE, AnsiStyle.BG_PLAYER);
        statsRow.append(multiplierLabel, AnsiStyle.FG_MUTED, AnsiStyle.BG_PLAYER);
        statsRow.append(multiplierText, AnsiStyle.FG_PURPLE, AnsiStyle.BG_PLAYER);
        statsRow.append(effectLabel, AnsiStyle.FG_MUTED, AnsiStyle.BG_PLAYER);

        int remainingWidth = width - statsRow.visibleLength();
        statsRow.append(AnsiStyle.truncatePlain(effectText, remainingWidth),
                player.hasEffect() ? AnsiStyle.FG_CYAN : AnsiStyle.FG_MUTED, AnsiStyle.BG_PLAYER);
        statsRow.padTo(width, AnsiStyle.BG_PLAYER);
        return statsRow.finish();
    }
}

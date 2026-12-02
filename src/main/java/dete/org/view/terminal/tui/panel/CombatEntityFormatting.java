package dete.org.view.terminal.tui.panel;

import dete.org.core.controller.Effect;
import dete.org.core.entity.Entity;

import java.util.Locale;

/**
 * Formata dados de entidades para exibição na TUI de combate.
 *
 * <p>Reúne os textos que aparecem em mais de um painel, como vida, nome,
 * número e efeito. É formatação pura: não desenha nem altera estado.</p>
 */
public final class CombatEntityFormatting {

    /** Margem usada para considerar um número inteiro. */
    private static final double INTEGER_TOLERANCE = 1e-6;

    private CombatEntityFormatting() {}

    /**
     * Devolve a vida atual arredondada, mantendo vivo quem tem vida entre 0
     * e 1.
     *
     * @param entity entidade consultada
     * @return vida atual em pontos inteiros
     */
    public static int displayLife(Entity entity) {
        double value = entity.getLife().getValue();
        if (value > 0 && value < 1) {
            return 1;
        }
        return (int) Math.round(value);
    }

    /**
     * Devolve o nome, ou um substituto quando o nome está vazio.
     *
     * @param name     nome original
     * @param fallback texto usado quando não há nome
     * @return nome para exibição
     */
    public static String safeName(String name, String fallback) {
        return (name == null || name.isBlank()) ? fallback : name;
    }

    /**
     * Formata um número sem casas decimais quando ele é inteiro.
     *
     * @param value valor a formatar
     * @return texto do número
     */
    public static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < INTEGER_TOLERANCE) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    /**
     * Formata o efeito ativo de uma entidade.
     *
     * @param entity entidade consultada
     * @return nome do efeito, ou {@code Nenhum}
     */
    public static String formatEffect(Entity entity) {
        if (!entity.hasEffect()) {
            return "Nenhum";
        }
        Effect effect = entity.getEffect();
        return effect.name() != null ? effect.name() : "Ativo";
    }
}

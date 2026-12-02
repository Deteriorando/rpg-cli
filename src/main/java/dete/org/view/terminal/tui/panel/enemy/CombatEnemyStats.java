package dete.org.view.terminal.tui.panel.enemy;

import dete.org.core.entity.entities.Enemy;
import dete.org.view.terminal.tui.panel.CombatEntityFormatting;

/**
 * Textos prontos do inimigo para os painéis.
 *
 * @param name           nome para exibição
 * @param className      nome da classe do inimigo
 * @param lifeText       vida no formato {@code atual / máxima}
 * @param damageText     dano formatado
 * @param multiplierText multiplicador formatado, com {@code x}
 * @param effectText     efeito ativo, ou {@code Nenhum}
 * @param hasEffect      se há um efeito ativo
 */
public record CombatEnemyStats(
        String name,
        String className,
        String lifeText,
        String damageText,
        String multiplierText,
        String effectText,
        boolean hasEffect
) {

    /**
     * Monta os textos a partir do inimigo.
     *
     * @param enemy inimigo consultado
     * @return textos prontos para os painéis
     */
    public static CombatEnemyStats from(Enemy enemy) {
        String lifeText = CombatEntityFormatting.displayLife(enemy)
                + " / " + (int) Math.round(enemy.getLife().getMaxValue());
        String multiplierText = "x"
                + CombatEntityFormatting.formatNumber(enemy.getMultiplier().getValue());

        return new CombatEnemyStats(
                CombatEntityFormatting.safeName(enemy.getName(), "Inimigo"),
                enemy.getEntityClass().getName(),
                lifeText,
                CombatEntityFormatting.formatNumber(enemy.getDamage().getValue()),
                multiplierText,
                CombatEntityFormatting.formatEffect(enemy),
                enemy.hasEffect()
        );
    }
}

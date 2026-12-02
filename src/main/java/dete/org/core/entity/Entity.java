package dete.org.core.entity;

import dete.org.core.controller.Effect;
import dete.org.core.dto.AttackResult;
import dete.org.core.entity.atributes.Damage;
import dete.org.core.entity.atributes.Life;
import dete.org.core.entity.atributes.Multiplier;

import java.util.Objects;

/**
 * O sistema de entidade foi feito para representar os personagens do
 * mundo do jogo. Existe uma classe abstrata genérica, `Entity`, e cada tipo
 * de entidade herda dela.
 *
 * <p>
 *     Para toda entidade que herdar da classe entity
 *     ela precisa respeitar as regras já impostas pela
 *     própria classe na hora da criação.
 * </p>
 *
 * <p>
 *     Todas as informações de criação estão nas próprias
 *     componentes de classes que compõe a entidade em si.
 *
 *     Os exemplo de classes são {@code Life}, {@code Damage},
 *     {@code Classes}, {@code Multiplier} e {@code Effect}.
 * </p>
 * */
public abstract class Entity implements EntityBehaviour {

    private static final int MULTIPLIER_CHANCE_PERCENT = 30;

    private final String name;
    private final Life life;
    private final Damage damage;
    private Classes entityClass;
    private final Multiplier multiplier;
    private Effect activeEffect;
    private final RegenCooldown regenCooldown = new RegenCooldown(); // Inicia disponível para a habilidade poder ser usada no início do combate
    private final ChanceRoller chanceRoller;

    /**
     * Cria uma entidade com os atributos informados e o nome padrão da
     * classe Java.
     *
     * @param initialLife      vida inicial
     * @param baseDamage       dano base
     * @param entityClass      classe da entidade (não pode ser nula)
     * @param multiplier multiplicador de atributos
     * @throws IllegalArgumentException se algum atributo estiver fora da faixa
     * @throws NullPointerException     se a classe for nula
     */
    public Entity(double initialLife, double baseDamage, Classes entityClass, double multiplier) {
        this(initialLife, baseDamage, entityClass, multiplier, null, new ChanceRoller());
    }

    /**
     * Cria uma entidade com os atributos e o nome informados.
     *
     * @param initialLife      vida inicial
     * @param baseDamage       dano base
     * @param entityClass      classe da entidade (não pode ser nula)
     * @param multiplier multiplicador de atributos
     * @param name             nome da entidade; se for nulo, usa o nome da classe Java
     * @throws IllegalArgumentException se algum atributo estiver fora da faixa
     * @throws NullPointerException     se a classe for nula
     */
    public Entity(double initialLife, double baseDamage, Classes entityClass, double multiplier, String name) {
        this(initialLife, baseDamage, entityClass, multiplier, name, new ChanceRoller());
    }

    /**
     * Cria uma entidade com o nome padrão da classe Java e recebendo o
     * sorteio de fora, para permitir testes determinísticos.
     *
     * @param initialLife      vida inicial
     * @param baseDamage       dano base
     * @param entityClass      classe da entidade (não pode ser nula)
     * @param multiplier multiplicador de atributos
     * @param chanceRoller     sorteio usado nos críticos e na regeneração
     * @throws IllegalArgumentException se algum atributo estiver fora da faixa
     * @throws NullPointerException     se a classe for nula
     */
    protected Entity(double initialLife, double baseDamage, Classes entityClass, double multiplier,
                     ChanceRoller chanceRoller) {
        this(initialLife, baseDamage, entityClass, multiplier, null, chanceRoller);
    }

    /**
     * Monta a entidade com todos os dados, incluindo o sorteio.
     *
     * @param initialLife      vida inicial
     * @param baseDamage       dano base
     * @param entityClass      classe da entidade (não pode ser nula)
     * @param multiplier multiplicador de atributos
     * @param name             nome da entidade; se for nulo, usa o nome da classe Java
     * @param chanceRoller     sorteio usado nos críticos e na regeneração
     * @throws IllegalArgumentException se algum atributo estiver fora da faixa
     * @throws NullPointerException     se a classe for nula
     */
    protected Entity(double initialLife, double baseDamage, Classes entityClass, double multiplier,
                     String name, ChanceRoller chanceRoller) {
        if (entityClass == null)
            throw new NullPointerException("O tipo da Classe não pode estar vazio!");
        if (chanceRoller == null)
            throw new NullPointerException("O sorteio de chances não pode estar vazio!");

        this.life = new Life(initialLife);
        this.damage = new Damage(baseDamage);
        this.multiplier = new Multiplier(multiplier);
        this.entityClass = entityClass;
        this.chanceRoller = chanceRoller;
        this.name = name != null ? name : getClass().getSimpleName();
    }

    /**
     * Realiza um ataque contra uma entidade.
     *
     * <p>
     * O dano pode ser reduzido por um efeito defensivo presente no alvo.
     * Após o cálculo, o dano é aplicado à vida do alvo. <br> <br>
     *
     * Pode haver uma chance de multiplicar o dano.
     * </p>
     *
     * @param target entidade que receberá o dano (não pode ser nula)
     * @return resultado do ataque, com o dano final causado e se foi crítico
     * @throws NullPointerException se o alvo for nulo
     */
    @Override
    public AttackResult attack(Entity target) {
        Objects.requireNonNull(target, "O alvo não pode ser nulo.");

        double damageToDeal = this.damage.getValue();
        boolean isCritical = chanceRoller.roll(MULTIPLIER_CHANCE_PERCENT);

        if (isCritical) {
            damageToDeal *= multiplier.getValue();
        }

        if (target.hasEffect()) {
            damageToDeal = target.getEffect().apply(damageToDeal);
            target.clearEffect();
        }

        target.getLife().takeDamage(damageToDeal);

        return new AttackResult(damageToDeal, isCritical);
    }

    /**
     * Regenera a vida da entidade.
     *
     * <p>Existe uma chance de 30% de aplicar o multiplicador de regeneração.
     * O valor calculado é então aplicado à vida da entidade.</p>
     *
     * @param value valor base da regeneração
     * @return valor total da cura calculada, independentemente de quanto foi
     *         efetivamente acrescentado à vida
     */
    @Override
    public double regeneration(double value) {
        boolean canMultiplyRegen = chanceRoller.roll(MULTIPLIER_CHANCE_PERCENT);

        if (canMultiplyRegen) {
            value *= multiplier.getValue();
        }

        life.regenerate(value);

        return value;
    }

    /** Avança um turno no tempo de recarga da regeneração. */
    public void updateCooldowns() {
        regenCooldown.update();
    }

    /**
     * Informa se a entidade está viva.
     *
     * @return {@code true} enquanto a vida for maior que zero
     */
    public boolean isAlive() { return this.life.getValue() > 0; }

    /**
     * Aplica um efeito defensivo que será consumido no próximo ataque.
     *
     * @param effect efeito a aplicar (não pode ser nulo)
     * @throws NullPointerException se o efeito for nulo
     */
    public void applyEffect(Effect effect) {
        this.activeEffect = Objects.requireNonNull(effect, "O efeito não pode ser nulo.");
    }

    /** Remove o efeito defensivo ativo, se houver. */
    public void clearEffect() { this.activeEffect = null; }

    /**
     * Informa se a entidade tem um efeito defensivo ativo.
     *
     * @return {@code true} se houver efeito ativo
     */
    public boolean hasEffect() { return this.activeEffect != null; }

    /**
     * Informa se a regeneração está disponível.
     *
     * @return {@code true} se a entidade puder regenerar
     */
    public boolean canRegenerate() { return regenCooldown.isAvailable(); }

    /**
     * Devolve quantos turnos faltam para a regeneração voltar.
     *
     * @return turnos restantes da recarga
     */
    public int getRegenCooldown() { return regenCooldown.getTurnsLeft(); }

    /** Coloca a regeneração em recarga depois de usada. */
    public void triggerRegenCooldown() { regenCooldown.trigger(); }

    /** Zera o tempo de recarga da regeneração. */
    public void resetCooldowns() { regenCooldown.reset(); }

    /**
     * Altera a vida da entidade.
     *
     * @param life nova vida
     */
    public void setLife(double life) { this.life.setValue(life); }

    /**
     * Altera o dano base da entidade.
     *
     * @param damage novo dano
     */
    public void setDamage(double damage) { this.damage.setValue(damage); }

    /**
     * Altera o multiplicador de dano da entidade.
     *
     * @param damageMultiplier novo multiplicador
     */
    public void setMultiplier(double damageMultiplier) { this.multiplier.setValue(damageMultiplier); }

    /**
     * Altera a classe da entidade.
     *
     * @param entityClass nova classe (não pode ser nula)
     * @throws NullPointerException se a classe for nula
     */
    public void setEntityClass(Classes entityClass) {
        if (entityClass == null) throw new NullPointerException("O tipo da Classe não pode estar vazio!");
        this.entityClass = entityClass;
    }

    /**
     * Devolve a classe da entidade.
     *
     * @return classe atual
     */
    public Classes getEntityClass() { return entityClass; }

    /**
     * Devolve o dano base da entidade.
     *
     * @return dano base
     */
    public Damage getDamage() { return damage; }

    /**
     * Devolve o multiplicador de dano da entidade.
     *
     * @return multiplicador de dano
     */
    public Multiplier getMultiplier() { return multiplier; }

    /**
     * Devolve a vida da entidade.
     *
     * @return vida atual
     */
    public Life getLife() { return life; }

    /**
     * Devolve o efeito defensivo ativo, se houver.
     *
     * @return efeito ativo ou {@code null}
     */
    public Effect getEffect() { return activeEffect; }

    /**
     * Devolve o nome da entidade.
     *
     * @return nome atual
     */
    public String getName() { return name; }
}

package dete.org.core.entity.atributes;

/**
 * <p>
 *     Uma Classe para gerir atributo para cada entidade existente, independente
 *     do tipo da entidade. Ela gerencia os seus proprios valores.
 * </p>
 * */

public class Damage {
    protected double value;
    protected final double minValue = 10, maxValue = 120;

    /**
     * Cria o atributo de dano.
     *
     * @param value dano inicial, entre 10 e 120
     * @throws IllegalArgumentException se o valor não for finito ou estiver
     *                                  fora da faixa
     */
    public Damage(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("O dano deve ser um valor finito.");
        }
        if (value < minValue || value > maxValue) {
            throw new IllegalArgumentException(
                    String.format(
                            "\nO Dano deve estar entre %.0f e %.0f.\n- Valor informado: %.0f",
                            minValue, maxValue, value
                    )
            );
        }
        this.value = value;
    }

    /**
     * Devolve o dano atual.
     *
     * @return dano atual
     */
    public double getValue() {
        return value;
    }

    /**
     * Altera o dano, recusando valores abaixo do mínimo e cortando valores
     * acima do máximo.
     *
     * @param value novo dano
     * @throws IllegalArgumentException se o valor não for finito ou for menor
     *                                  que o mínimo
     */
    public void setValue(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("O dano deve ser um valor finito.");
        }
        if (value < minValue) throw new IllegalArgumentException("O valor não pode ser menor que " + minValue);
        this.value = Math.min(value, maxValue);
    }

    @Override
    public String toString() {
        return "\n- Dano: " + value;
    }
}

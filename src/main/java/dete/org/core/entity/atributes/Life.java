package dete.org.core.entity.atributes;

/**
 * <p>
 *     É um atributo que gerencia a vida de entidades, ela gerencia os seus
 *     próprios valores.
 * </p>
 */


public class Life {
    protected double value;
    protected final double minValue = 820, maxValue = 2200;

    /**
     * Cria o atributo de vida.
     *
     * @param value vida inicial, entre 820 e 2200
     * @throws IllegalArgumentException se o valor não for finito ou estiver
     *                                  fora da faixa
     */
    public Life(double value){
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("A vida deve ser um valor finito.");
        }
        if (value < minValue || value > maxValue) {
            throw new IllegalArgumentException(
                    String.format(
                            "\nA vida deve estar entre %.0f e %.0f.\n- Valor informado: %.0f",
                            minValue, maxValue, value
                    )
            );
        }
        this.value = value;
    }

    /**
     * Devolve a vida atual.
     *
     * @return vida atual
     */
    public double getValue() {
        return value;
    }

    /**
     * Devolve o máximo de vida permitido.
     *
     * @return vida máxima
     */
    public double getMaxValue() {
        return maxValue;
    }

    /**
     * Altera a vida, cortando valores negativos para zero e valores acima do
     * máximo para o máximo.
     *
     * @param value nova vida
     * @throws IllegalArgumentException se o valor não for finito
     */
    public void setValue(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("A vida deve ser um valor finito.");
        }
        if (value < 0) {
            this.value = 0;
            return;
        }
        this.value = Math.min(value, maxValue);
    }

    /**
     * Tira dano da vida atual.
     *
     * @param damageValue dano a tirar
     */
    public void takeDamage(double damageValue) {
        setValue(getValue() - damageValue);
    }

    /**
     * Soma uma regeneração à vida atual.
     *
     * @param regenerateValue valor a somar
     */
    public void regenerate(double regenerateValue) {
        setValue(getValue() + regenerateValue);
    }


    @Override
    public String toString() {
        return "\n- Vida: " + value;
    }
}

package dete.org.core.entity.atributes;

/**
 * <p>
 *     Uma Classe que vai multiplicar os valores de outros atributos para
 *     cada entidade existente. Ela gerencia os seus próprios valores.
 * </p>
 * */

public class Multiplier {
    protected double value;
    protected final double minValue = 1, maxValue = 10;

    /**
     * Cria o atributo multiplicador.
     *
     * @param value multiplicador inicial, entre 1 e 10
     * @throws IllegalArgumentException se o valor não for finito ou estiver
     *                                  fora da faixa
     */
    public Multiplier(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("O multiplicador deve ser um valor finito.");
        }
        if (value < minValue || value > maxValue) {
            throw new IllegalArgumentException(
                    String.format(
                            "\nO Multiplicador deve estar entre %.0f e %.0f.\n- Valor informado: %.0f",
                            minValue, maxValue, value
                    )
            );
        }
        this.value = value;
    }

    /**
     * Devolve o multiplicador atual.
     *
     * @return multiplicador atual
     */
    public double getValue() {
        return value;
    }

    /**
     * Altera o multiplicador, recusando valores abaixo do mínimo e cortando
     * valores acima do máximo.
     *
     * @param value novo multiplicador
     * @throws IllegalArgumentException se o valor não for finito ou for menor
     *                                  que o mínimo
     */
    public void setValue(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("O multiplicador deve ser um valor finito.");
        }
        if (value < minValue) throw new IllegalArgumentException("O valor não pode ser menor que " + minValue);
        this.value = Math.min(value, maxValue);
    }

    @Override
    public String toString() {
        return "\n- Multiplicador: " + value;
    }
}

package dete.org.view.terminal.tui.input;

/**
 * Retorno visual e sonoro das interações de entrada.
 *
 * <p>A leitura de teclas avisa o que aconteceu; quem implementa decide como
 * reagir (tocar som, redesenhar a tela). Assim, a leitura não conhece
 * {@code SoundEffects} nem o renderer.</p>
 */
public interface CombatInputFeedback {

    /**
     * Avisa que a seleção foi movida.
     *
     * @param changed {@code true} se a seleção realmente mudou de posição
     */
    void selectionMoved(boolean changed);

    /** Pede um redesenho sem efeito sonoro. */
    void renderRequested();

    /** Avisa que o jogador confirmou uma ação. */
    void confirmationRequested();
}

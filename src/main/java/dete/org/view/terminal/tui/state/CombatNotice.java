package dete.org.view.terminal.tui.state;

/**
 * Aviso temporário mostrado no painel de decisão.
 *
 * <p>Um aviso pode ser informativo ou de alerta; o alerta muda a cor na
 * tela.</p>
 */
public final class CombatNotice {

    private String message;
    private boolean alert;

    /**
     * Devolve o texto do aviso.
     *
     * @return texto, ou {@code null} quando não há aviso
     */
    public String getMessage() {
        return message;
    }

    /**
     * Informa se o aviso é um alerta.
     *
     * @return {@code true} para avisos de erro
     */
    public boolean isAlert() {
        return alert;
    }

    /**
     * Define o aviso atual.
     *
     * @param message texto do aviso
     * @param alert   se o aviso deve aparecer como alerta
     */
    public void set(String message, boolean alert) {
        this.message = message;
        this.alert = alert;
    }

    /** Remove o aviso atual. */
    public void clear() {
        this.message = null;
        this.alert = false;
    }
}

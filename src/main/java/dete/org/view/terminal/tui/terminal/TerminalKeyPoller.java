package dete.org.view.terminal.tui.terminal;

import dete.org.view.terminal.tui.terminal.TerminalSession.KeyEvent;
import dete.org.view.terminal.tui.terminal.TerminalSession.KeyType;
import dete.org.view.terminal.tui.terminal.TerminalSession.Size;

import java.io.IOException;
import java.io.InputStream;

/**
 * Espera uma tecla e percebe quando a janela muda de tamanho.
 *
 * <p>Enquanto não há tecla disponível, consulta o tamanho do terminal de
 * tempos em tempos. Quando ele muda, chama o aviso de redimensionamento para
 * a tela ser redesenhada.</p>
 */
final class TerminalKeyPoller {

    /** Intervalo entre consultas de tamanho. */
    private static final long RESIZE_CHECK_INTERVAL_MILLISECONDS = 200;

    /** Intervalo de espera entre leituras. */
    private static final long POLL_SLEEP_MILLISECONDS = 25;

    private final TerminalSizeReader sizeReader;
    private Size lastSize;

    /**
     * Cria o leitor de teclas.
     *
     * @param sizeReader leitor usado para detectar redimensionamento
     */
    TerminalKeyPoller(TerminalSizeReader sizeReader) {
        this.sizeReader = sizeReader;
    }

    /**
     * Guarda o tamanho atual como referência para detectar mudanças.
     *
     * @param size tamanho atual do terminal
     */
    void rememberSize(Size size) {
        this.lastSize = size;
    }

    /**
     * Espera uma tecla no modo raw.
     *
     * @param rawModeActive se o modo raw está ligado
     * @param resizeAction  ação executada quando a janela muda de tamanho
     * @return próxima tecla, ou {@link KeyType#EOF} se a leitura terminar
     */
    KeyEvent poll(boolean rawModeActive, Runnable resizeAction) {
        if (!rawModeActive) {
            return KeyEvent.of(KeyType.EOF);
        }

        InputStream input = System.in;
        long lastResizeCheck = System.currentTimeMillis();

        try {
            while (true) {
                if (input.available() > 0) {
                    return TerminalKeyReader.read(input);
                }

                lastResizeCheck = checkResize(lastResizeCheck, resizeAction);
                Thread.sleep(POLL_SLEEP_MILLISECONDS);
            }
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return KeyEvent.of(KeyType.EOF);
        } catch (IOException ioException) {
            return KeyEvent.of(KeyType.EOF);
        }
    }

    private long checkResize(long lastResizeCheck, Runnable resizeAction) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastResizeCheck < RESIZE_CHECK_INTERVAL_MILLISECONDS) {
            return lastResizeCheck;
        }

        Size currentSize = sizeReader.query(true);
        if (!currentSize.equals(lastSize)) {
            lastSize = currentSize;
            if (resizeAction != null) {
                resizeAction.run();
            }
        }
        return currentTime;
    }
}

package dete.org.view.terminal.tui.terminal;

import dete.org.view.terminal.tui.terminal.TerminalSession.KeyEvent;
import dete.org.view.terminal.tui.terminal.TerminalSession.KeyType;

import java.io.IOException;
import java.io.InputStream;

/**
 * Converte os bytes crus do terminal em {@link KeyEvent}.
 *
 * <p>Teclas comuns chegam como um byte; as setas e outras teclas especiais
 * chegam como sequências de escape CSI/SS3. A classe também separa um Esc
 * isolado de uma sequência, esperando alguns milissegundos por mais bytes.</p>
 */
final class TerminalKeyReader {

    /** Quantidade de tentativas para descobrir se o Esc é isolado. */
    private static final int ESCAPE_WAIT_ATTEMPTS = 4;

    /** Espera entre tentativas de Esc isolado, em milissegundos. */
    private static final long ESCAPE_WAIT_MILLISECONDS = 10;

    /** Espera entre tentativas de sequência CSI/SS3, em milissegundos. */
    private static final long SEQUENCE_WAIT_MILLISECONDS = 5;

    /** Byte de fim de arquivo (Ctrl+D no modo raw). */
    private static final int END_OF_FILE = -1;

    /** Byte de Ctrl+D. */
    private static final int CONTROL_D = 4;

    /** Byte de retorno de carro. */
    private static final int CARRIAGE_RETURN = '\r';

    /** Byte de nova linha. */
    private static final int LINE_FEED = '\n';

    /** Byte de tabulação. */
    private static final int TABULATION = '\t';

    /** Byte de backspace em terminais modernos. */
    private static final int DELETE = 127;

    /** Byte de backspace em terminais antigos. */
    private static final int BACKSPACE = 8;

    /** Byte de escape. */
    private static final int ESCAPE = 27;

    private TerminalKeyReader() {}

    /**
     * Lê a próxima tecla do fluxo de entrada.
     *
     * @param input fluxo do terminal
     * @return tecla lida
     * @throws IOException          se a leitura falhar
     * @throws InterruptedException se a espera for interrompida
     */
    static KeyEvent read(InputStream input) throws IOException, InterruptedException {
        int readByte = input.read();

        if (readByte == END_OF_FILE || readByte == CONTROL_D) {
            return KeyEvent.of(KeyType.EOF);
        }
        if (readByte == CARRIAGE_RETURN || readByte == LINE_FEED) {
            return KeyEvent.of(KeyType.ENTER);
        }
        if (readByte == TABULATION) {
            return KeyEvent.of(KeyType.TAB);
        }
        if (readByte == DELETE || readByte == BACKSPACE) {
            return KeyEvent.of(KeyType.BACKSPACE);
        }
        if (readByte >= '0' && readByte <= '9') {
            return KeyEvent.digit(readByte - '0');
        }
        if (readByte == ESCAPE) {
            return readEscapeSequence(input);
        }
        return KeyEvent.ofChar((char) readByte);
    }

    private static KeyEvent readEscapeSequence(InputStream input)
            throws IOException, InterruptedException {
        if (!waitForAvailableByte(input, ESCAPE_WAIT_ATTEMPTS, ESCAPE_WAIT_MILLISECONDS)) {
            return KeyEvent.of(KeyType.ESCAPE);
        }

        int nextByte = input.read();
        if (nextByte != '[' && nextByte != 'O') {
            return KeyEvent.of(KeyType.ESCAPE);
        }

        if (!waitForAvailableByte(input, ESCAPE_WAIT_ATTEMPTS, SEQUENCE_WAIT_MILLISECONDS)) {
            return KeyEvent.of(KeyType.ESCAPE);
        }

        int sequenceCode = input.read();
        while (sequenceCode >= '0' && sequenceCode <= '?' && input.available() > 0) {
            sequenceCode = input.read();
        }

        return switch (sequenceCode) {
            case 'A' -> KeyEvent.of(KeyType.UP);
            case 'B' -> KeyEvent.of(KeyType.DOWN);
            case 'C' -> KeyEvent.of(KeyType.RIGHT);
            case 'D' -> KeyEvent.of(KeyType.LEFT);
            case 'Z' -> KeyEvent.of(KeyType.LEFT);
            default -> KeyEvent.of(KeyType.ESCAPE);
        };
    }

    private static boolean waitForAvailableByte(InputStream input,
                                                int attempts,
                                                long waitMilliseconds)
            throws IOException, InterruptedException {
        for (int attempt = 0; attempt < attempts; attempt++) {
            if (input.available() > 0) {
                return true;
            }
            Thread.sleep(waitMilliseconds);
        }
        return input.available() > 0;
    }
}

package dete.org.view.terminal;

import dete.org.core.input.PlayerInput;
import dete.org.view.terminal.tui.controller.CombatTuiController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Centraliza a leitura de entradas do usuário através do terminal.
 *
 * <p>Lê linhas diretamente de {@code System.in} sem buffer antecipado para
 * coexistir com o modo raw da TUI de combate, tratando EOF com segurança
 * quando executado sem TTY.</p>
 */
public class InputScanner implements PlayerInput {

    /** Tamanho inicial do buffer de uma linha. */
    private static final int LINE_BUFFER_SIZE = 32;

    private boolean endOfInput = false;
    private Scanner fallbackScanner;

    /**
     * Retorna apenas um número. Quando a TUI de combate está ativa, delega
     * para a leitura de teclas (setas, números e Enter) em TTY ou para a
     * leitura de linha quando não há TTY.
     *
     * @return número digitado, ou {@code -1} quando a entrada termina
     */
    @Override
    public int getCodeInt() {
        CombatTuiController combatTui = CombatTuiController.getActive();
        if (combatTui != null) {
            int choice = combatTui.readChoiceCode(this::readIntFromLine);
            if (combatTui.isEofReached()) {
                endOfInput = true;
            }
            return choice;
        }
        return readIntFromLine();
    }

    /**
     * Lê um número de uma linha, ignorando linhas vazias.
     *
     * @return número lido, ou {@code -1} quando a entrada termina ou não é
     *         um número
     */
    private int readIntFromLine() {
        String line;
        while ((line = readLineUnbuffered()) != null) {
            if (line.isBlank()) {
                continue;
            }

            String token = line.strip().split("\\s+", 2)[0];
            try {
                return Integer.parseInt(token);
            } catch (NumberFormatException numberFormatException) {
                return -1;
            }
        }
        return -1;
    }

    /** Consome a próxima linha da entrada. */
    @Override
    public void next() {
        readLineUnbuffered();
    }

    /**
     * Informa se a entrada terminou.
     *
     * @return {@code true} depois de EOF
     */
    @Override
    public boolean isEndOfInput() {
        return endOfInput;
    }

    /**
     * Devolve o scanner de apoio usado por outros pontos do jogo.
     *
     * @return scanner de {@code System.in}
     */
    public Scanner getScanner() {
        if (fallbackScanner == null) {
            fallbackScanner = new Scanner(System.in);
        }
        return fallbackScanner;
    }

    /**
     * Lê uma linha sem esperar por buffer do terminal.
     *
     * @return linha lida, ou {@code null} no fim da entrada
     */
    private String readLineUnbuffered() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream(LINE_BUFFER_SIZE);
        try {
            while (true) {
                int readByte = System.in.read();
                if (readByte == -1) {
                    if (buffer.size() == 0) {
                        endOfInput = true;
                        return null;
                    }
                    break;
                }
                if (readByte == '\n') {
                    break;
                }
                if (readByte != '\r') {
                    buffer.write(readByte);
                }
            }
            return buffer.toString(StandardCharsets.UTF_8);
        } catch (IOException ioException) {
            endOfInput = true;
            return null;
        }
    }
}

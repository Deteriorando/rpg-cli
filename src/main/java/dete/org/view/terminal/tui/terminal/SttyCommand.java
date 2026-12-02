package dete.org.view.terminal.tui.terminal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * Executa comandos {@code stty} no terminal atual.
 *
 * <p>Centraliza a criação do processo, o tempo limite e a leitura da saída.
 * Falhas devolvem {@code null} para que quem chamou siga pelo caminho seguro.</p>
 */
final class SttyCommand {

    /** Tempo máximo de espera de um comando {@code stty}. */
    private static final long TIMEOUT_MILLISECONDS = 1000;

    private SttyCommand() {}

    /**
     * Executa {@code stty} com os argumentos dados.
     *
     * @param arguments argumentos do comando
     * @return saída do comando sem espaços nas pontas, ou {@code null} em falha
     */
    static String run(String... arguments) {
        String[] command = new String[arguments.length + 1];
        command[0] = "stty";
        System.arraycopy(arguments, 0, command, 1, arguments.length);

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectInput(ProcessBuilder.Redirect.INHERIT);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            boolean finished = process.waitFor(TIMEOUT_MILLISECONDS, TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                return null;
            }
            if (process.exitValue() != 0) {
                return null;
            }
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException ioException) {
            return null;
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}

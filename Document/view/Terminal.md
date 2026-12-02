# Terminal, TTY e stty

A TUI do jogo não desenha sozinha: ela depende do terminal. Este
documento explica os conceitos de **TTY** e **stty**, como o projeto
usa os dois e quais são as armadilhas. Ele fica na camada de
apresentação (`view/terminal`) e não é usado pelo `core`.

## TTY: o canal interativo

TTY vem de *teletypewriter* (o terminal de teletipo antigo). Hoje
significa **um dispositivo de terminal ligado ao processo**.

Quando um terminal é aberto, o kernel cria um **PTY**
(*pseudo-terminal*), algo como `/dev/pts/3`. O processo Java fica
ligado a ele:

```
teclado -> emulador de terminal (janela) -> PTY (/dev/pts/3) -> processo Java
                                                ^
                                      o kernel guarda o modo aqui
```

Dizer que "há um TTY" significa que a entrada e a saída padrão estão
ligadas a um terminal interativo de verdade, e não a um arquivo, pipe
ou outro processo:

| Situação | Há TTY? |
|----------|---------|
| `java -jar jogo.jar` no terminal | sim |
| `echo "oi" \| java -jar jogo.jar` | não (stdin é pipe) |
| `java -jar jogo.jar > log.txt` | não (stdout é arquivo) |
| console do IntelliJ (sem emulação) | normalmente não |

### Como o projeto detecta

Em `TerminalSession.hasInteractiveConsole()`:

```java
var console = System.console();
if (console == null || !console.isTerminal()
        || "dumb".equalsIgnoreCase(System.getenv("TERM"))) {
    return false; // sem TUI
}
```

- `System.console()` só existe quando há console;
- `isTerminal()` (Java 22+) confirma que é interativo de verdade;
- `TERM=dumb` indica um terminal sem recursos de tela.

## Modo canônico e modo raw

O kernel controla como a digitação chega ao processo. Os dois modos
que importam aqui são:

| Modo | Comportamento |
|------|---------------|
| **canônico** (padrão) | o kernel segura a entrada até o Enter; trata backspace e Ctrl-C |
| **raw** | entrega cada byte na hora, sem edição e sem esperar Enter |

A TUI precisa de **raw** porque:

- as setas chegam como sequências de escape (`\033[A`);
- em modo canônico, `System.in.read()` bloqueia até o Enter e o jogo
  travaria;
- sem `-echo`, as teclas digitadas não aparecem duplicadas na tela.

## stty: configurando o TTY

`stty` (*set tty*) é um **comando Unix** que lê e altera as
configurações do terminal — o `termios` do kernel. **Não é API Java**:
o projeto chama o binário com `ProcessBuilder`.

Comandos usados:

| Comando | Para quê |
|---------|----------|
| `stty -g` | salva a configuração atual numa string |
| `stty -icanon -echo -ixon min 1 time 0` | entra em raw: sem buffer de linha, sem eco, sem flow control, lê 1 byte sem timeout |
| `stty size` | retorna `linhas colunas` |
| `stty <string-salva>` | restaura o terminal ao sair |

O `ProcessBuilder` usa `redirectInput(INHERIT)` para que o `stty`
fale com o **mesmo terminal** do processo Java, e não com um pipe
interno. Cada chamada tem timeout de 1 segundo.

> Alternativa: bibliotecas como JLine fazem o mesmo sem chamar
> `stty`, mas adicionam dependência. O projeto optou por não ter
> dependências de runtime.

## Fluxo no projeto

`TerminalSession.enterTui()` faz, nesta ordem:

1. confere se há TTY (`System.console()` + `isTerminal()` + `TERM`);
2. em `RawTerminalMode.enter()`, roda `stty -g` e guarda o estado em
   `savedSttyState`;
3. ainda em `RawTerminalMode`, roda `stty -icanon -echo -ixon min 1 time 0`;
4. instala um **shutdown hook** para restaurar o terminal se o
   programa morrer;
5. entra na tela alternativa e esconde o cursor
   (`\033[?1049h\033[?25l`);
6. lê o tamanho com `stty size`.

Na saída (`close()`), o inverso: mostra o cursor, sai da tela
alternativa e roda `stty <estado-salvo>`.

Durante o combate:

- `paintFrame` reposiciona o cursor e redesenha (`\033[H` + `\033[J`);
- `readKeyWatchingResize` lê teclas e, a cada 200 ms, consulta o
  tamanho para detectar redimensionamento;
- `TerminalKeyReader` converte os bytes em `KeyEvent` (setas,
  dígitos, Enter, Esc).

## Onde ficam os arquivos

O `TerminalSession` é uma fachada; cada responsabilidade fica em uma
classe própria:

```
view/terminal/tui/terminal/
├── TerminalSession.java      # fachada: coordenada as partes abaixo
├── RawTerminalMode.java      # stty -g, modo raw e restauração
├── SttyCommand.java          # execução de stty com timeout
├── TerminalScreen.java       # tela alternativa, cursor e pintura
├── TerminalSizeReader.java   # stty size e fallback por variáveis
├── TerminalKeyPoller.java    # espera de tecla e resize
└── TerminalKeyReader.java    # bytes -> KeyEvent

view/terminal/tui/style/
└── AnsiStyle.java            # cores, estilos e LineBuilder
```

Na entrada, `TerminalSession.enterTui()` liga o modo raw, instala o
shutdown hook, entra na tela alternativa e guarda o tamanho inicial.
Na saída, `close()` restaura a tela e o terminal.

## Por que isso é o ponto central

Porque é o **portão**: sem TTY não há raw mode, não há leitura de
seta e não há tela alternativa. Todo o resto da TUI depende dessa
decisão. Também é a parte mais frágil:

- depende do binário `stty`, que não existe no Windows;
- depende de tempo (timeout de 1 s por chamada);
- se o programa cair sem restaurar, o terminal fica sem eco — a
  recuperação é `stty sane` ou `reset`.

## Capacidade x política

Há duas decisões diferentes que não devem ficar na mesma classe:

1. **Capacidade do ambiente**: existe TTY? qual o tamanho? suporta
   ANSI? — responsabilidade da infraestrutura de terminal.
2. **Política da aplicação**: vou usar a TUI ou o modo texto? —
   responsabilidade da camada de apresentação.

Hoje essa separação está respeitada: `TerminalSession` cuida da
capacidade do ambiente e `CombatTuiController.startCombat` só define a
instância ativa depois de `isInteractiveTty()` confirmar que a TUI
pode rodar. Sem TTY, a instância continua nula e os presenters usam o
caminho de texto simples.

A direção para o futuro é escolher uma única `CombatView` no início
(`TuiCombatView` ou `PlainCombatView`), em vez de consultar o modo a
cada chamada.

## Limitações e armadilhas

| Situação | O que acontece |
|----------|----------------|
| Pipe ou redirecionamento | não há TTY; a TUI não deveria desenhar frames |
| Console do IntelliJ | normalmente não é TTY; ative **Emulate terminal in output console** ou rode num terminal real |
| Windows | `stty` não existe; a TUI não ativa |
| Programa encerrado à força | terminal pode ficar sem eco; rode `stty sane` |
| `TERM=dumb` | a TUI é desligada de propósito |

## Como diagnosticar

```bash
test -t 0 && echo "stdin é TTY" || echo "stdin NÃO é TTY"
test -t 1 && echo "stdout é TTY" || echo "stdout NÃO é TTY"
tty            # mostra o dispositivo, ex.: /dev/pts/3
stty -a        # mostra o modo atual (icanon, echo etc.)
echo "$TERM"   # terminal declarado
```

Se `stdin` e `stdout` não forem TTY, a TUI não tem como ler teclas
nem desenhar corretamente. Nesse caso, o esperado é cair no modo
texto.

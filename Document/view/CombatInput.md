# Leitura de entrada da TUI

Este documento descreve como a TUI de combate lê as teclas do jogador e
as transforma em escolhas. O objetivo da separação é simples: a leitura
não conhece regras de combate, som nem desenho; ela só traduz teclas em
comandos e aplica esses comandos à seleção.

## Fluxo

```
CombatTuiController.readChoiceCode
        │
        ▼
CombatInputReader.readChoice
        │
        ├── sem TTY ──► leitor de linha (plainInputReader)
        │
        └── com TTY ──► TerminalSession.readKeyWatchingResize
                              │
                              ▼
                        TerminalKeyPoller
                              │
                              ▼
                        TerminalKeyReader      (bytes -> KeyEvent)
                              │
                              ▼
                        CombatKeyBindings      (KeyEvent -> CombatKeyCommand)
                              │
                              ▼
                        CombatInputReader      (aplica ao CombatTuiState)
                              │
                              ▼
                        CombatInputFeedback    (som e redesenho)
```

## Onde ficam os arquivos

```
view/terminal/tui/
├── terminal/
│   ├── TerminalSession.java          # fachada do terminal
│   ├── RawTerminalMode.java           # modo raw e restauração
│   ├── SttyCommand.java               # execução de stty
│   ├── TerminalScreen.java            # tela alternativa e pintura
│   ├── TerminalSizeReader.java        # tamanho do terminal
│   ├── TerminalKeyPoller.java         # espera de tecla + resize
│   └── TerminalKeyReader.java         # bytes -> KeyEvent
└── input/
    ├── CombatCommand.java            # comandos semânticos
    ├── CombatKeyCommand.java         # comando + dígito, quando houver
    ├── CombatKeyBindings.java        # tecla -> comando
    ├── CombatInputReader.java        # laço de leitura e aplicação
    └── CombatInputFeedback.java      # contrato de som/redesenho
```

## Comandos

`CombatCommand` é um enum com os comandos que a TUI entende:

| Comando | Significado |
|---------|-------------|
| `MOVE_PREVIOUS` | move a seleção para a esquerda/cima |
| `MOVE_NEXT` | move a seleção para a direita/baixo |
| `SELECT` | escolhe diretamente pelo número digitado |
| `CONFIRM` | confirma a opção atual |
| `CANCEL` | volta ou cancela, quando o contexto permite |
| `END_OF_INPUT` | a entrada terminou (EOF ou Ctrl+D) |
| `IGNORE` | tecla sem efeito no contexto |

## Mapeamento de teclas

`CombatKeyBindings` é pura: recebe um `KeyEvent` e devolve um
`CombatKeyCommand`.

| Tecla | Comando |
|-------|---------|
| Seta esquerda, seta cima, `a`, `h` | `MOVE_PREVIOUS` |
| Seta direita, seta baixo, Tab, `d`, `l` | `MOVE_NEXT` |
| `0` a `9` | `SELECT` com o dígito |
| Enter | `CONFIRM` |
| Esc, Backspace, `q` | `CANCEL` |
| EOF, Ctrl+D | `END_OF_INPUT` |

Na tela de fim de combate, `resolveExit` tem um mapeamento próprio:
Enter e espaço confirmam a saída; Esc, `q`, EOF e Ctrl+D saem sem
confirmar; as demais teclas são ignoradas.

## Como a escolha é devolvida

`CombatInputReader.readChoice` devolve um código numérico, igual ao que
o `core` já espera:

- no modo de ação: `1`, `2` ou `3`;
- no inventário: `1` até a quantidade de pilhas, e `0` para Voltar;
- EOF no modo de ação devolve `-1`; no inventário devolve `0`.

Sem TTY, a leitura delega para `plainInputReader`, que lê uma linha
comum. Esse é o caminho usado em pipe, redirecionamento ou console que
não é um terminal interativo.

## Som e redesenho

A leitura não chama `SoundEffects` nem o renderer. Ela avisa por
`CombatInputFeedback`:

| Método | Quando é chamado | O que o controlador faz |
|--------|------------------|--------------------------|
| `selectionMoved(changed)` | setas, Tab ou `a`/`d` | toca som se mudou e redesenha |
| `renderRequested()` | escolha direta por número | redesenha |
| `confirmationRequested()` | confirmação de saída | toca som de confirmação |

## Como adicionar uma tecla

1. Se a tecla já chega como um `KeyType`, basta adicionar o `case` em
   `CombatKeyBindings.resolve`.
2. Se for um caractere novo, inclua-o em `resolveCharacter`.
3. Se o comportamento for novo, crie um valor em `CombatCommand` e
   trate-o em `CombatInputReader.applyCommand`.
4. Se precisar de som ou redesenho diferente, estenda
   `CombatInputFeedback` e ajuste o controlador.

## Regras seguidas

- A leitura não importa o `core` além dos tipos que o estado já expõe.
- O laço de teclas fica em uma classe só (`CombatInputReader`).
- O mapeamento de teclas fica em uma classe só (`CombatKeyBindings`).
- O controlador não tem `switch` de teclas.

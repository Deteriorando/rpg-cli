# Estado da TUI de combate

`CombatTuiState` guarda o que a tela precisa saber durante uma partida:
jogador, inimigo, rodada, tela atual, seleção, histórico e aviso. Ele é
uma **fachada**: a lógica de cada parte fica em uma classe em `state/`.

O estado não conhece terminal, som nem desenho. Quem altera é o
`CombatTuiController`; quem lê é o renderer e os painéis.

## Onde ficam os arquivos

```
view/terminal/tui/state/
├── CombatTuiState.java          # fachada + enums + HistoryEntry
├── CombatSelection.java         # ação e item selecionados
├── CombatHistory.java           # lista de eventos (mais recente primeiro)
└── CombatNotice.java            # aviso e se ele é alerta
```

## O que fica na fachada

| Campo | Tipo | Para quê |
|-------|------|----------|
| `player` | `Player` | jogador do combate |
| `enemy` | `Enemy` | inimigo do combate |
| `round` | `int` | rodada atual, no mínimo 1 |
| `mode` | `Mode` | tela atual |
| `finalRounds` | `int` | rodadas mostradas no fim, no mínimo 1 |
| `selection` | `CombatSelection` | ação e item selecionados |
| `history` | `CombatHistory` | eventos do combate |
| `notice` | `CombatNotice` | aviso do painel de decisão |

## Telas (`Mode`)

| Modo | Quando aparece |
|------|----------------|
| `ACTION_SELECT` | o jogador escolhe atacar, defender ou usar item |
| `INVENTORY_SELECT` | o jogador escolhe um item da mochila |
| `ENEMY_TURN` | o inimigo está agindo |
| `VICTORY` | o inimigo foi derrotado |
| `DEFEAT` | o jogador caiu |

## Eventos (`EventKind`)

O tipo do evento escolhe a cor da linha no histórico:

| Tipo | Uso |
|------|-----|
| `CRITICAL_ENEMY` | crítico do inimigo; também destaca a última linha |
| `ENEMY_NORMAL` | ataque normal do inimigo |
| `PLAYER_CRITICAL` | crítico do jogador |
| `PLAYER_NORMAL` | ataque normal do jogador |
| `DEFENSE` | alguém entrou em defesa |
| `HEAL` | cura, regeneração ou item usado |
| `INFO` | aviso informativo, como ação inválida |

Cada entrada é um `HistoryEntry(round, message, kind)`. O histórico
guarda no máximo 50 entradas e sempre devolve uma cópia, do evento mais
recente para o mais antigo.

## Seleção

`CombatSelection` cuida de dois índices:

- **ação**: 0 = Atacar, 1 = Defender, 2 = Usar item; o movimento dá a
  volta com `Math.floorMod`;
- **item**: 0 até a quantidade de pilhas; o último índice é o botão
  Voltar. O movimento inclui o Voltar no ciclo.

`clampItemSelection` existe para quando a mochila encolhe: se o índice
ficou fora da faixa, volta para 0. O controlador chama esse ajuste
depois de usar um item; o desenho não altera mais o estado.

## Aviso

`CombatNotice` guarda uma mensagem e um indicador de alerta. O alerta
muda a cor no painel de decisão. `clearStatusNotice` é chamado quando o
jogador se move ou confirma algo.

## Quem altera o estado

| Ação | Quem chama | O que muda |
|------|------------|------------|
| começar rodada | `CombatTuiController.onRoundStart` | `round` |
| pedir decisão | `onPlayerDecisionPrompt` | `mode` |
| abrir mochila | `onInventoryPrompt` | seleção de item + `mode` |
| turno do inimigo | `onEnemyTurnStart` | `mode` |
| ataque/defesa/regeneração | `CombatHistoryPresenter` | histórico + aviso |
| usar item | `onItemUsed` | histórico + ajuste da seleção |
| fim de combate | `onVictory` / `onDefeat` | `mode`, `finalRounds`, histórico |

A leitura de teclas altera apenas a seleção e o aviso, por meio do
`CombatInputReader`.

## Thread

Toda a TUI roda na thread principal do jogo. O estado não usa
`synchronized`; a única concorrência real é o shutdown hook do
terminal, que restaura o `stty` e não mexe no estado.

## Como adicionar um campo

1. Se for um dado simples da partida (rodada, modo, rodadas finais),
   coloque na fachada `CombatTuiState`.
2. Se for um grupo com regra própria (seleção, histórico, aviso), crie
   uma classe em `state/` e delegue pela fachada.
3. Se o renderer precisar ler, exponha um `get` na fachada.
4. Se o controlador precisar alterar, exponha um método com nome de
   intenção (`moveItem`, `addHistory`, `setStatusNotice`).

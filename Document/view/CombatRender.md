# Desenho da TUI de combate

Este documento descreve como a tela de combate é montada. A ideia
central é separar três coisas que antes ficavam no mesmo lugar:

1. **medidas** — quantas colunas/linhas cada parte ocupa;
2. **conteúdo** — quais linhas cada painel desenha;
3. **montagem** — margens, centralização e texto final do terminal.

Nenhuma dessas etapas altera o estado do combate. O desenho é puro:
recebe o estado e devolve texto.

## Fluxo

```
CombatTuiRenderer.render(state, colunas, linhas, interactiveTerminal)
        │
        ├── CombatLayout.plan(...) ──► CombatLayoutPlan
        │
        ├── terminal estreito/baixo? ──► CombatCompactRenderer
        │
        ├── CombatScreenComposer.compose(state, plan)
        │        ├── CombatPanelFrame      (bordas)
        │        ├── CombatHeaderPanel     (título e rodada)
        │        ├── CombatEnemyPanel      (inimigo)
        │        ├── CombatStatusPanels    (jogador + histórico)
        │        └── CombatDecisionPanel   (escolha do jogador)
        │
        ├── linhas não cabem? ──► CombatCompactRenderer
        │
        └── CombatFrameAssembler.assemble(linhas, plan, interactiveTerminal)
```

## Onde ficam os arquivos

```
view/terminal/tui/
├── render/
│   ├── CombatTuiRenderer.java        # orquestra o desenho
│   ├── CombatLayout.java             # breakpoints e medidas
│   ├── CombatLayoutPlan.java         # valor imutável do layout
│   ├── CombatScreenComposer.java     # ordem dos painéis
│   ├── CombatFrameAssembler.java     # margens e texto final
│   └── CombatCompactRenderer.java    # versão reduzida
└── panel/
    ├── CombatPanelFrame.java         # bordas e linhas em branco
    ├── CombatHeaderPanel.java        # cabeçalho
    ├── CombatStatusPanels.java       # faixa do meio
    ├── CombatPlayerPanel.java        # painel do jogador
    ├── CombatHistoryPanel.java       # painel do histórico
    ├── CombatItemLabels.java         # textos dos itens
    ├── CombatEntityFormatting.java   # vida, nome, número e efeito
    ├── CombatHpBar.java              # barra de vida
    └── enemy/                        # tudo que é específico do inimigo
        ├── CombatEnemyPanel.java     # porta do painel do inimigo
        ├── CombatEnemyPortraitPanel.java # inimigo com retrato
        ├── CombatEnemySummaryPanel.java  # inimigo sem retrato
        ├── CombatEnemyPanelParts.java    # rótulos compartilhados
        ├── CombatEnemyStats.java     # textos prontos do inimigo
        └── CombatAsciiArt.java       # retrato em ASCII
```

## Medidas do layout

`CombatLayout` concentra os números que antes estavam espalhados pelo
renderer:

| Constante | Valor | Efeito |
|-----------|-------|--------|
| `ULTRA_COMPACT_MAXIMUM_COLUMNS` | 63 | abaixo disso, modo compacto |
| `ULTRA_COMPACT_MAXIMUM_ROWS` | 17 | abaixo disso, modo compacto |
| `CENTERED_FRAME_MINIMUM_COLUMNS` | 80 | a partir daqui o quadro é centralizado |
| `MAXIMUM_FRAME_WIDTH` | 118 | largura máxima do quadro |
| `SIDE_BY_SIDE_MINIMUM_INNER_WIDTH` | 70 | jogador e histórico lado a lado |
| `PORTRAIT_MINIMUM_INNER_WIDTH` | 82 | largura mínima para o retrato do inimigo |
| `PORTRAIT_MINIMUM_ROWS` | 29 | altura mínima para o retrato |
| `LOOSE_SPACING_MINIMUM_ROWS` | 34 | linhas em branco entre seções |
| `COMPACT_STATS_MAXIMUM_ROWS` | 25 | atributos do inimigo compactos |
| `TALL_DECISION_MINIMUM_ROWS` | 26 | painel de decisão com 5 linhas em vez de 3 |

O resultado é um `CombatLayoutPlan`, um `record` imutável com largura do
quadro, margens, largura interna e as decisões acima. Quem desenha não
recalcula nada.

## Ordem do quadro completo

`CombatScreenComposer` monta as linhas nesta ordem:

1. borda superior do quadro;
2. cabeçalho com título e rodada;
3. linha em branco (só em terminais altos);
4. painel do inimigo;
5. linha em branco;
6. jogador e histórico lado a lado ou empilhados;
7. linha em branco;
8. painel de decisão;
9. borda inferior.

As linhas internas do meio e da decisão vêm do `CombatLayoutPlan` e são
repassadas aos painéis.

## Montagem final

`CombatFrameAssembler` cuida apenas do texto que vai para o terminal:

- em TTY, usa `\r\n` como quebra de linha;
- em TTY, centraliza verticalmente com no máximo 2 linhas de respiro em
  cima e completa o resto da altura embaixo;
- em TTY, aplica as margens esquerda e direita do layout;
- fora de TTY, não aplica margens nem preenche a altura.

O preenchimento horizontal de cada linha é responsabilidade dos painéis,
que usam `LineBuilder.padTo`.

## Modo compacto

`CombatCompactRenderer` é usado quando:

- o terminal é menor que 64 colunas ou 18 linhas; ou
- as linhas do quadro completo não cabem na altura disponível.

Ele mostra, no máximo, uma linha de cada parte:

```
RPG CLI | RODADA 03
INI: Goblin 1500/2200
JOG: Dete 1500/2200
03 Goblin causou 44 de dano.
2> 1 Atacar 2 Defender 3 Item
```

Se a altura não permitir todas, as linhas do meio são cortadas e a
linha de ação é sempre mantida por último.

## Como adicionar ou mudar um painel

1. Para mudar só o conteúdo de um painel, edite a classe em `panel/`
   (ou em `panel/enemy/`, quando for do inimigo). Ela recebe largura,
   estado e linhas, e devolve linhas.
2. Para mudar a ordem dos painéis, edite `CombatScreenComposer`.
3. Para mudar um breakpoint, edite `CombatLayout`; não coloque números
   de layout dentro dos painéis.
4. Para uma tela nova, prefira criar uma classe em `decision/` e
   encaixá-la em `CombatDecisionPanel`.

## Igualdade visual

A reorganização não mudou o texto gerado. A saída foi comparada com a
versão anterior em várias combinações de largura (40 a 140 colunas),
altura (12 a 40 linhas), modo (`ACTION_SELECT`, `INVENTORY_SELECT`,
`ENEMY_TURN`, `VICTORY`, `DEFEAT`), presença de histórico e presença de
aviso. Os 1.440 quadros gerados ficaram idênticos.

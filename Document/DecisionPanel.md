# Painel de decisão da TUI

O painel de decisão é a parte da tela de combate em que o jogador
escolhe o que fazer. Ele aparece com o título **DECISAO**, na parte
de baixo da tela.

Este documento descreve como o painel é montado e como cada
responsabilidade ficou separada. Ele fica na camada de apresentação
(`view/terminal/tui`) e não é usado pelo `core`.

## O que o painel mostra

O conteúdo muda conforme o modo do combate (`CombatTuiState.Mode`):

| Modo | Tela | O que aparece |
|------|------|---------------|
| `ACTION_SELECT` | Ação | Botões Atacar, Defender e Usar item |
| `INVENTORY_SELECT` | Inventário | Um botão por pilha de itens e o botão Voltar |
| `ENEMY_TURN` | Turno do inimigo | Aviso de que o inimigo está agindo |
| `VICTORY` e `DEFEAT` | Fim de combate | Resultado, rodadas e botão Voltar ao menu |

Toda tela segue a mesma ordem: uma **linha de título**, os
**botões** e uma **linha de atalhos**. Quando o painel é alto o
bastante (5 linhas ou mais), há linhas em branco de respiro entre
essas partes.

## Onde ficam os arquivos

```
view/terminal/tui/
├── CombatDecisionPanel.java      # porta de entrada do painel
└── decision/                     # o conteúdo de cada tela
    ├── DecisionPanelParts.java
    ├── DecisionActionScreen.java
    ├── DecisionInventoryScreen.java
    ├── DecisionEnemyTurnScreen.java
    └── DecisionCombatEndScreen.java
```

## Classes e responsabilidades

| Classe | Responsabilidade |
|--------|------------------|
| `CombatDecisionPanel` | Escolhe a tela conforme o modo e coloca a borda e o título. É a única classe usada por quem está fora da pasta `decision`. |
| `DecisionActionScreen` | Tela de escolha da ação. |
| `DecisionInventoryScreen` | Tela de escolha do item, incluindo os textos dos botões e a janela deslizante. |
| `DecisionEnemyTurnScreen` | Tela mostrada durante o turno do inimigo. |
| `DecisionCombatEndScreen` | Tela de vitória ou derrota. |
| `DecisionPanelParts` | Peças compartilhadas: linha de título com aviso, botão, atalhos, linhas de respiro e cores dos botões. |

A `CombatTuiRenderer` continua chamando as mesmas duas funções de
antes: `CombatDecisionPanel.buildDecisionPanel` e
`CombatDecisionPanel.inventoryLabels`.

## O que as telas usam de fora da pasta

Como as telas estão em outro pacote (`tui.decision`), o que elas usam
do pacote `tui` precisa ser público:

- `CombatPanelFrame` e o método `blankLine`;
- `CombatStatusPanels` e o método `safeName`.

## Como funciona o botão

Cada botão tem um marcador de seleção (` > ` quando selecionado), um
atalho colorido entre colchetes (como `[1]`) e o texto. As cores
de cada tipo de botão ficam em `DecisionPanelParts` como
`ButtonColors`: fundo ativo, fundo inativo e cor do atalho.

## Janela deslizante do inventário

Quando há mais botões do que cabem na largura do painel, a tela de
inventário mostra uma janela:

1. começa no botão anterior ao selecionado, se ele couber ao lado do
   selecionado; senão, começa no próprio selecionado;
2. adiciona botões até faltar largura para o próximo.

## Como adicionar uma nova tela

1. Crie uma classe pública `Decision<Nome>Screen` em `decision/`, com um
   método `public static List<String> buildRows(CombatTuiState, int contentWidth, int panelRows)`.
2. Use as peças de `DecisionPanelParts` para montar as linhas.
3. Inclua o novo modo no `switch` de `CombatDecisionPanel`.

## Comportamento

Esta mudança foi uma reorganização: o texto e as cores gerados são
os mesmos de antes. Foram comparadas as saídas do código antigo e do
novo em mais de 6,5 milhões de combinações de modo, largura, altura,
aviso, seleção e conteúdo da mochila, sem nenhuma diferença.

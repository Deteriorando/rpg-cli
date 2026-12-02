# Player — especificação para testes

## O que a classe faz

`Player` é a entidade do jogador. Ela herda vida, dano, multiplicador,
efeito e recarga da `Entity`, e acrescenta duas coisas:

1. o **inventário de 8 slots**, privado, acessado por operações de alto
   nível;
2. a troca de classe e a restauração dos atributos no fim do combate.

O `Player` transforma erros de inventário em resultados normais de jogo:

- mochila cheia devolve `false`, em vez de lançar exceção;
- item que não pode ser largado devolve `DropResult.NON_DROPPABLE`;
- item que o jogador não tem devolve `false` ou `NOT_ENOUGH_ITEMS`.

As regras estão em [Sistema de inventário](../core/Inventory.md) e
[Sistema de entidade](../core/EntitySystem.md).

## Contrato

| Membro | Responsabilidade |
|--------|------------------|
| `new Player(Classes)` / `new Player(Classes, String)` | cria o jogador com os atributos da classe |
| `changeClass(Classes)` | troca a classe e aplica os novos atributos |
| `resetToClassStats()` | limpa efeito, zera recarga e restaura os atributos da classe |
| `addItemToInventory(Item)` | tenta guardar uma unidade |
| `addItemToInventory(Item, int)` | tenta guardar a quantidade inteira |
| `dropItem(Item, int)` | tenta largar; devolve um `DropResult` |
| `useItem(Item)` | usa o item e consome uma unidade se for `CONSUMABLE` |
| `hasItem(Item, int)` | confere a quantidade possuída |
| `getInventorySlots()` | devolve os slots como somente leitura |

## Comportamento esperado

### Criação e classe

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar `new Player(Classes.HUMAN, "Dete")` | vida, dano e multiplicador iguais aos `playerStats` de HUMAN; nome `"Dete"` | `playerStartsWithTheStatsOfItsClass` |
| Criar `new Player(Classes.HUMAN)` | nome `"Player"` | `playerWithoutNameUsesTheJavaClassName` |
| Criar com classe nula | `NullPointerException` | `nullClassIsRejected` |
| Trocar para `Classes.WIZARD` | classe, vida, dano e multiplicador passam a ser os de WIZARD | `changingClassReplacesTheStats` |
| Trocar para classe nula | `NullPointerException` e a classe anterior continua | `changingToNullClassThrowsAndKeepsTheCurrentClass` |
| Chamar `resetToClassStats()` depois de perder vida, receber efeito e acionar recarga | vida, dano e multiplicador voltam aos da classe; efeito some; recarga zera | `resetToClassStatsRestoresEverything` |

### Inventário

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar um jogador e encher com 8 espadas não empilháveis | as 8 cabem; a nona adição devolve `false` | `playerInventoryHoldsEightSlots` |
| Adicionar uma unidade pelo método de um argumento | `true` e `hasItem(item, 1)` verdadeiro | `addingOneUnitUsesTheSingleItemOverload` |
| Adicionar mais do que cabe | `false` e nada é alterado | `addingMoreThanFitsReturnsFalseAndChangesNothing` |
| Adicionar item nulo ou quantidade menor ou igual a zero | `IllegalArgumentException` | `addingInvalidItemOrQuantityThrowsIllegalArgumentException` |
| Consultar `hasItem` com a quantidade exata | `true` | `hasItemReportsTheOwnedQuantity` |
| Consultar `hasItem` com uma unidade a mais | `false` | `hasItemReturnsFalseAboveTheOwnedQuantity` |
| Consultar `hasItem(null, 1)` | `IllegalArgumentException` | `hasItemRejectsNullItem` |
| Consultar `hasItem(item, 0)` ou `hasItem(item, -1)` | `IllegalArgumentException` | `hasItemRejectsNonPositiveQuantity` |
| Tentar alterar a lista de slots por fora | `UnsupportedOperationException` | `slotListIsReadOnly` |

### Largar

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Largar item `NON_DROPPABLE` com quantidade maior do que a possuída | `DropResult.NON_DROPPABLE`; a checagem de quantidade possuída nem acontece | `droppingANonDroppableItemIsRefusedBeforeCheckingQuantity` |
| Largar mais do que o jogador tem | `DropResult.NOT_ENOUGH_ITEMS` e nada é removido | `droppingMoreThanOwnedReturnsNotEnoughItemsAndChangesNothing` |
| Largar uma unidade de um item possuído | `DropResult.SUCCESS` e a unidade sai do inventário | `droppingAnOwnedItemRemovesItAndReturnsSuccess` |
| Largar item nulo | `IllegalArgumentException` | `droppingNullItemThrowsIllegalArgumentException` |
| Largar quantidade zero ou negativa | `IllegalArgumentException` | `droppingNonPositiveQuantityThrowsIllegalArgumentException` |

### Usar

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Usar item que o jogador não tem | `false`, sem chamar `use` | `usingAnItemThePlayerDoesNotHaveReturnsFalse` |
| Usar item `CONSUMABLE` possuído | `true`, efeito aplicado e uma unidade removida | `usingAConsumableRemovesOneUnit` |
| Usar item não consumível possuído | `true`, efeito aplicado e o item continua | `usingANonConsumableKeepsTheItem` |
| Usar o último item consumível | `true` e o slot fica vazio | `usingTheLastConsumableEmptiesTheSlot` |
| Usar item nulo | `IllegalArgumentException` | `usingNullItemThrowsIllegalArgumentException` |

Para testar `use` sem depender de sorte, use um item de teste cujo
`use` só registra que foi chamado. A cura da `HealthPotion` pertence ao
[Item](Item.md) e à [Entity](Entity.md).

## Erros e validações

| Entrada | Exceção | Quando |
|---------|---------|--------|
| classe nula no construtor ou em `changeClass` | `NullPointerException` | antes de qualquer alteração |
| item nulo em `addItemToInventory`, `dropItem`, `useItem` ou `hasItem` | `IllegalArgumentException` | antes de qualquer alteração ou consulta |
| quantidade menor ou igual a zero em `addItemToInventory`, `dropItem` ou `hasItem` | `IllegalArgumentException` | antes de qualquer alteração ou consulta |

O `dropItem` valida item e quantidade primeiro. Depois, confere
`NON_DROPPABLE` **antes** de conferir a quantidade possuída. Essa ordem
é uma regra do jogo e merece um teste próprio: um item não largável
nunca chega à checagem de posse.

## Bordas e lacunas

1. **`NON_DROPPABLE` + `TRADABLE`:** o `Item` proíbe essa combinação, então
   não é possível construir o caso para testar a prioridade entre as
   duas regras.
2. **Nome nulo:** `new Player(Classes.HUMAN, null)` usa `"Player"`, não
   lança exceção. O documento da `Entity` diz que nome nulo usa o nome
   da classe Java; o teste pode fixar isso.

## Fora de escopo

- Empilhamento, transbordo e contagem de slots: pertencem ao
  [Inventory](Inventory.md).
- Ataque, regeneração, efeito e recarga: pertencem à [Entity](Entity.md).
- Escolha do item pela tela: pertence ao `InventoryController` e à
  `view`, que ainda não têm documento de teste.

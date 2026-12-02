# Inventory — especificação para testes

## O que a classe faz

`Inventory` guarda itens em uma lista de slots. Cada slot tem um item e
uma quantidade. A classe decide onde cada unidade cabe, quando abre um
slot novo e quanto sobra, sem conhecer o jogador nem o terminal.

`InventorySlot` é a estrutura de leitura de um slot: item e quantidade.
Quem cria e altera slots é o próprio `Inventory`.

As regras de negócio estão em [Sistema de inventário](../core/Inventory.md).
Este documento só traduz essas regras para resultados observáveis.

## Contrato

| Membro | Responsabilidade |
|--------|------------------|
| `new Inventory(int slotLimit)` | cria um inventário vazio com o limite de slots |
| `addItem(Item, int)` | adiciona tudo ou nada, completando pilhas e abrindo slots |
| `canAdd(Item, int)` | responde se tudo cabe, sem alterar nada |
| `removeItem(Item, int)` | remove tudo ou nada, dos slots mais recentes para os mais antigos |
| `countOf(Item)` | soma as unidades do item em todos os slots |
| `contains(Item, int)` | responde se há pelo menos a quantidade pedida |
| `getSlots()` | devolve uma visão somente leitura dos slots |
| `InventorySlot.getItem()` / `getQuantity()` | consulta um slot |

## Comportamento esperado

### Criação

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar um inventário com 2 slots | `getSlots()` vazio e `countOf` igual a zero | `newInventoryStartsEmpty` |
| Criar um inventário com 0 slots e tentar adicionar | `canAdd` falso e `addItem` lança `InventoryFullException` | `inventoryWithoutSlotsRejectsEveryItem` |
| Criar um inventário com limite negativo | `IllegalArgumentException` | `negativeSlotLimitIsRejectedOnCreation` |

### Adição e empilhamento

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Adicionar 6 poções (pilha 10) | um slot com 6 | `addingAStackableItemUsesOneSlot` |
| Adicionar 8 poções a um slot com 6 | primeiro slot vai a 10 e o segundo recebe 4 | `stackableItemsFillTheCurrentSlotAndSpillOverToANewOne` |
| Adicionar exatamente o que cabe (14 em 2 slots) | operação aceita e os dois slots ficam cheios | `canAddAcceptsTheExactRemainingSpace` |
| Preencher um slot parcialmente e adicionar mais do mesmo item | completa o slot existente antes de abrir outro | `addingAnItemFillsExistingStacksBeforeOpeningANewSlot` |
| Adicionar um item diferente com espaço livre no inventário | abre um slot novo e não mistura os itens | `addingADifferentItemNeverMixesStacks` |
| Adicionar 2 espadas não empilháveis | dois slots, uma unidade em cada | `unstackableItemsUseOneSlotPerUnit` |
| Adicionar duas instâncias diferentes de poção com o mesmo id | as duas entram na mesma pilha | `sameIdMeansSameItemEvenForDifferentInstances` |
| Adicionar um item não largável | o inventário aceita normalmente | `inventoryAcceptsNonDroppableItems` |

### `canAdd`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Perguntar se 14 poções cabem em 2 slots com 6 | `true` | `canAddReportsWhenEverythingFits` |
| Perguntar se 15 poções cabem em 2 slots com 6 | `false` | `canAddReportsWhenSomethingDoesNotFit` |
| Perguntar sem adicionar | o inventário continua exatamente como estava | `canAddReportsWithoutChangingTheInventory` |
| Perguntar uma quantidade gigante (`Integer.MAX_VALUE`) | `false`, sem estouro de conta e sem alteração | `hugeQuantityDoesNotOverflowAndChangesNothing` |

### Remoção

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Remover 6 de 14 poções em dois slots (10 e 4) | sobra um slot com 8 | `removeItemConsumesNewestSlotsFirstAndDeletesEmptySlots` |
| Remover parte de um slot | o slot continua existindo com a quantidade restante | `removingAPartialStackKeepsTheSlot` |
| Remover exatamente a quantidade de um slot | o slot vazio é apagado | `removingAnExactStackDeletesTheSlot` |
| Remover 2 de 14 poções em dois slots (10 e 4) | o slot mais recente cai de 4 para 2; o primeiro continua 10 | `removingConsumesTheNewestSlotFirst` |
| Remover mais do que o inventário tem | `IllegalStateException` e nada muda | `removingMoreThanOwnedThrowsAndChangesNothing` |
| Remover um item que não está no inventário | `IllegalStateException` | `removingAnAbsentItemThrowsIllegalStateException` |
| Remover um item não largável | o inventário remove normalmente; a proibição é do `Player` | `inventoryRemovesNonDroppableItemsNormally` |

### Consultas

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Contar 14 poções divididas em dois slots | `14` | `countOfSumsEverySlotOfTheSameItem` |
| Contar um item ausente | `0` | `countOfReturnsZeroForAnAbsentItem` |
| `countOf(null)` | `IllegalArgumentException` | `countOfRejectsNullItem` |
| `contains` com a quantidade exata | `true` | `containsReportsTheMinimumQuantity` |
| `contains` com uma unidade a mais | `false` | `containsReturnsFalseAboveTheOwnedQuantity` |
| `contains(null, 1)` | `IllegalArgumentException` | `containsRejectsNullItem` |
| `contains(item, 0)` ou `contains(item, -1)` | `IllegalArgumentException` | `containsRejectsNonPositiveQuantity` |
| Pegar a lista de slots e tentar `clear()` | `UnsupportedOperationException` | `slotListIsReadOnlyForOutsideCode` |
| Pegar a lista e adicionar um item depois | a lista enxerga o novo slot | `slotListIsALiveViewOfTheInventory` |

## Erros e validações

| Entrada | Exceção | Quando |
|---------|---------|--------|
| `slotLimit` negativo no construtor | `IllegalArgumentException` | na criação |
| `item` nulo em `addItem`, `canAdd`, `removeItem`, `countOf` ou `contains` | `IllegalArgumentException` | antes de qualquer alteração ou consulta |
| `quantity <= 0` em `addItem`, `canAdd`, `removeItem` ou `contains` | `IllegalArgumentException` | antes de qualquer alteração ou consulta |
| adicionar mais do que cabe | `InventoryFullException` | depois de `canAdd` dizer que não cabe |
| remover mais do que existe | `IllegalStateException` | depois de contar as unidades |

A validação de argumentos acontece antes da checagem de espaço. Por
isso, item nulo lança `IllegalArgumentException`, e não
`InventoryFullException`.

## Atomicidade

As duas operações de escrita são atômicas:

- `addItem` chama `canAdd` antes de tocar nos slots. Se não couber, o
  inventário fica idêntico ao que era.
- `removeItem` conta as unidades antes de remover. Se faltar, nenhum
  slot é alterado.

Os testes de falha devem conferir **o estado depois da exceção**, não só
a exceção.

## Bordas e lacunas

1. **Visão versus cópia:** `getSlots()` devolve uma visão imutável, mas
   viva, da lista interna. Isso está de acordo com "visão somente
   leitura" em `Inventory.md`; o teste deve fixar essa semântica.
2. **Item com id repetido e propriedades diferentes:** o inventário
   compara apenas o id. O espaço livre de um slot existente é calculado
   pelo item que já está nele; o limite do item novo só vale para slots
   novos. Não há regra escrita para essa mistura; o teste deve evitar
   essa combinação.

## Fora de escopo

- Regras de `NON_DROPPABLE` e de consumo ao usar item: pertencem ao
  [Player](Player.md).
- Propriedades e validações do item: pertencem ao [Item](Item.md).
- Impressão da mochila: pertence à `view` e não é testada aqui.

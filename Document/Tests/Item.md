# Item — especificação para testes

## O que a classe faz

`Item` é a base abstrata de todo item do jogo. Ela guarda a identidade
(id, nome e descrição), o tipo, o limite de pilha e as propriedades. O
efeito de uso fica no método abstrato `use`, implementado por cada item
concreto.

`ItemProperties` é o conjunto de comportamentos possíveis, `ItemType` é
a categoria mostrada na mochila e `HealthPotion` é o único item concreto
hoje.

As regras estão em [Sistema de itens](../core/Items.md). O inventário
que usa essas propriedades está em [Inventory](Inventory.md).

## Contrato

| Membro | Responsabilidade |
|--------|------------------|
| `new Item(id, name, description, type, maxStackSize, properties...)` | valida e guarda os dados fixos do item |
| `getId()` | devolve o id sempre em maiúsculas |
| `getName()`, `getDescription()`, `getType()` | devolvem os textos e a categoria |
| `getMaxStackSize()` | devolve o limite de pilha informado |
| `getProperties()` | devolve o conjunto de propriedades, somente leitura |
| `hasProperty(ItemProperties)` | responde se a propriedade existe |
| `use(Entity)` | aplica o efeito do item em quem o usa |

## Comportamento esperado

### Construção e getters

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar um item com id `"health_potion"` | `getId()` devolve `"HEALTH_POTION"` | `itemIdIsStoredInUpperCase` |
| Criar um item com nome, descrição, tipo e limite | os getters devolvem exatamente os valores informados | `itemKeepsNameDescriptionTypeAndStackLimit` |
| Passar a mesma propriedade duas vezes | o conjunto guarda uma única ocorrência | `duplicatePropertiesAreStoredOnlyOnce` |
| Passar `STACKABLE` e `CONSUMABLE` | `hasProperty` é verdadeiro para as duas | `itemReportsItsProperties` |
| Passar só `CONSUMABLE`, só `EQUIPPABLE` ou só `KEY_ITEM` | o item é aceito em cada caso | `eachExclusivePropertyIsAcceptedAlone` |
| Tentar alterar o conjunto de propriedades por fora | `UnsupportedOperationException` | `propertySetIsReadOnlyForOutsideCode` |
| Chamar `toString()` | texto no formato `id: ..., name: ..., description: ..., type: ...` | `toStringShowsIdNameDescriptionAndType` |

### Propriedades proibidas

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| `CONSUMABLE` + `EQUIPPABLE` juntas | `IllegalArgumentException` | `consumableAndEquippableTogetherAreRejected` |
| `CONSUMABLE` + `KEY_ITEM` juntas | `IllegalArgumentException` | `consumableAndKeyItemTogetherAreRejected` |
| `EQUIPPABLE` + `KEY_ITEM` juntas | `IllegalArgumentException` | `equippableAndKeyItemTogetherAreRejected` |
| `CONSUMABLE` + `EQUIPPABLE` + `KEY_ITEM` juntas | `IllegalArgumentException` | `allExclusivePropertiesTogetherAreRejected` |
| `NON_DROPPABLE` + `TRADABLE` juntas | `IllegalArgumentException` | `nonDroppableAndTradableTogetherAreRejected` |

### Limite de pilha

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Item `STACKABLE` com limite 1 | aceito | `stackableItemWithStackLimitOneIsAccepted` |
| Item `STACKABLE` com limite 0 | `IllegalArgumentException` | `stackableItemWithStackLimitBelowOneIsRejected` |
| Item `STACKABLE` com limite negativo | `IllegalArgumentException` | `stackableItemWithNegativeStackLimitIsRejected` |
| Item não empilhável com limite 0 | aceito; o limite é ignorado pelo inventário | `unstackableItemMayHaveZeroStackLimit` |
| Item não empilhável com limite negativo | `IllegalArgumentException` | `negativeStackLimitIsRejectedEvenWhenNotStackable` |

### Entradas inválidas

| Entrada | Exceção | Teste proposto |
|---------|---------|----------------|
| Lista de propriedades nula (`(ItemProperties[]) null`) | `NullPointerException` | `nullPropertyArrayIsRejected` |
| Uma propriedade nula dentro da lista | `NullPointerException` | `nullPropertyElementIsRejected` |
| Id nulo | `NullPointerException` | `nullItemIdIsRejected` |
| Nome nulo | `NullPointerException` | `nullItemNameIsRejected` |
| Descrição nula | `NullPointerException` | `nullItemDescriptionIsRejected` |
| Tipo nulo | `NullPointerException` | `nullItemTypeIsRejected` |

## `HealthPotion`

`HealthPotion` é o item concreto que recupera vida. Ela demonstra como
um item novo deve ser escrito: dados fixos no construtor e efeito em
`use`.

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar `new HealthPotion(80)` | id `HEALTH_POTION`, nome `Poção de Vida`, tipo `POTION`, pilha 10, `STACKABLE` e `CONSUMABLE` | `healthPotionHasTheExpectedMetadata` |
| Conferir a descrição | menciona o valor de cura informado | `healthPotionDescriptionMentionsTheHealAmount` |
| Usar a poção em uma entidade que registra a cura | `use` encaminha exatamente o valor de cura para `regeneration` | `healthPotionUseForwardsTheHealAmount` |
| Usar a poção em uma entidade real | a cura passa pela regeneração da entidade, com a chance de 30% de multiplicar | `healthPotionHealsThroughEntityRegeneration` |

Para o teste de encaminhamento, use uma subclasse de `Entity` que
sobrescreve `regeneration` e guarda o valor recebido. Assim o teste não
depende de sorte. A regra dos 30% pertence à [Entity](Entity.md).

## Bordas e lacunas

1. **`InvalidItemException`:** a exceção existe em
   `core/inventory/exceptions`, mas não é lançada por ninguém. Não vira
   teste até ter uso.
2. **Propriedades sem efeito:** `EQUIPPABLE`, `KEY_ITEM` e `TRADABLE`
   ainda não mudam nenhum comportamento do jogo. Só a presença no
   conjunto pode ser testada.
3. **`hasProperty(null)`:** devolve `false`, porque o conjunto é um
   `EnumSet`. Não há regra escrita; não testar até decidir se a consulta
   deve recusar propriedade nula.

## Fora de escopo

- Empilhamento e transbordo: pertencem ao [Inventory](Inventory.md).
- Consumo de uma unidade ao usar: pertence ao [Player](Player.md).
- Como a mochila mostra o item: pertence à `view`.

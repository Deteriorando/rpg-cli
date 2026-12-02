# Especificações de teste

Esta pasta guarda o **contrato comportamental** das classes do `core`
antes de elas ganharem testes automatizados. Cada documento responde a
duas perguntas:

1. O que a classe deveria fazer?
2. Qual resultado observável se espera em cada situação?

O teste nasce daqui, e não da leitura do código. A regra está em
[Testes](../development/Testing.md): se um teste só confirma o que o
código faz hoje, um bug existente vira "comportamento esperado".

## Ordem de leitura

| Documento | Classes e feature | Regra de origem |
|-----------|-------------------|-----------------|
| [Inventory](Inventory.md) | `Inventory`, `InventorySlot` | [Inventory](../core/Inventory.md) |
| [Item](Item.md) | `Item`, `ItemProperties`, `ItemType`, `HealthPotion` | [Itens](../core/Items.md) |
| [Attributes](Attributes.md) | `Life`, `Damage`, `Multiplier` | [Entidade](../core/EntitySystem.md) |
| [Player](Player.md) | `Player` | [Inventory](../core/Inventory.md), [Entidade](../core/EntitySystem.md) |
| [Entity](Entity.md) | `Entity`, `ChanceRoller`, `RegenCooldown`, `Effect`, `AttackResult` | [Entidade](../core/EntitySystem.md) |
| [Classes](Classes.md) | `Classes`, `ClassStats`, `Enemy` | [Entidade](../core/EntitySystem.md) |

Os documentos estão na ordem de prioridade do
[Testes](../development/Testing.md): `Inventory` primeiro, por ser a
regra mais bem documentada e não depender de sorte nem de terminal.
`Item` e `Attributes` são peças menores e podem ser feitas antes se você
preferir começar pelo mais simples; o importante é não começar `Player`
antes de `Inventory` e `Entity`.

Ordem prática sugerida, que respeita as dependências de código:

1. `Attributes` — menor superfície, sem colaboradores.
2. `Item` — vira dado de teste para o inventário.
3. `Inventory` — a regra com mais casos documentados.
4. `Entity` — usa os atributos e um `ChanceRoller` fixo.
5. `Player` — combina inventário e entidade.
6. `Classes` — dados de criação, por último.

## Ainda sem documento

Os assuntos abaixo também são `core`, mas ficam para uma fase seguinte
porque dependem de dublês de apresentador e de entrada:

| Assunto | Classes | Por que esperar |
|---------|---------|-----------------|
| Fluxo de combate | `Controller`, `ActionPlayerController`, `ActionEnemyController` | precisam de `CombatPresenter` e `PlayerInput` falsos |
| Escolha de item | `InventoryController` | precisa de `InventoryPresenter` e `PlayerInput` falsos |
| Criação de personagens | `ConfigureEnemy`, `ConfigurePlayer` | dependem de sorteio e de entrada |
| Contratos de saída | `CombatPresenter`, `InventoryPresenter`, `MenuPresenter`, `PlayerInput` | são interfaces; o valor está em testar quem as usa |

Quando esses documentos forem criados, eles entram nesta mesma pasta e
na tabela acima.

## Fluxo de implementação

| Fase | O que entra | Estado |
|------|-------------|--------|
| 0 | `pom.xml` com JUnit e Surefire, um teste de fumaça e `mvn test` funcionando | a fazer |
| 1 | Núcleo determinístico: os seis documentos desta pasta | especificado |
| 2 | Unidades puras da TUI: teclas, layout, ANSI, barra de vida, estado | ainda sem documento |
| 3 | Snapshots do `CombatTuiRenderer` | ainda sem documento |
| 4 | Costuras de I/O: teclado e som injetáveis | ainda sem documento |

A fase 1 é intencionalmente sequencial. Só comece `Player` quando
`Inventory` e `Entity` estiverem verdes, e só comece `Entity` quando os
atributos estiverem verdes.

## Convenções

- O teste fica em `src/test/java`, **no mesmo pacote** da classe testada.
- O nome da classe é `<Classe>Test`; quando um assunto crescer demais,
  divida em mais de uma classe em vez de passar de 250 linhas.
- O método é escrito em inglês e em camelCase, dizendo o que o jogo faz:
  `removingMoreThanOwnedThrowsAndChangesNothing`.
- O `@DisplayName` é em português e descreve o mesmo comportamento para
  quem lê o relatório.
- Um comportamento por teste. Se o nome precisar de "e", são dois testes.
- Javadoc na classe de teste, dizendo o que ela confere e qual documento
  tem a regra.
- Nomes completos também nos testes: `slotIndex`, `healthPotion`,
  `remainingQuantity`, nunca `i`, `p` ou `q`.
- Sem `if` ou `for` na parte de conferir. O teste deve ser simples o
  bastante para não precisar de teste.
- Sem sorteio real. Quando a regra envolver 30%, entregue um
  `ChanceRoller` fixo pelo construtor protegido da `Entity`.
- Confira o **tipo** da exceção, não o texto da mensagem. Mensagem muda
  com facilidade e não é contrato.
- O teste precisa conseguir falhar: quebre o código de propósito uma vez
  e confirme que ele acusa.
- Nunca altere o código do jogo só para o teste passar. Se a regra
  parecer errada, registre o achado.

## Estrutura dos arquivos

```
src/test/java/dete/org/
├── core/
│   ├── inventory/
│   │   ├── InventoryTest.java
│   │   ├── ItemTest.java
│   │   └── items/HealthPotionTest.java
│   └── entity/
│       ├── atributes/
│       │   ├── LifeTest.java
│       │   ├── DamageTest.java
│       │   └── MultiplierTest.java
│       ├── entities/
│       │   ├── PlayerTest.java
│       │   └── EnemyTest.java
│       ├── EntityTest.java
│       ├── ChanceRollerTest.java
│       ├── RegenCooldownTest.java
│       └── ClassesTest.java
└── support/
    └── TestEntities.java          # opcional: doubles pequenos
```

Fixtures só entram quando realmente repetirem. Um `TestEntities` com
`fixedRoller(boolean)` e `entityWith(name, roller)` já resolve a maior
parte; não crie uma classe-base de teste.

## Modelo de documento

Cada documento desta pasta segue a mesma forma:

```markdown
# Feature — especificação para testes

## O que a classe faz
Uma responsabilidade, em poucas linhas.

## Comportamento esperado
| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|

## Erros e validações
| Entrada | Exceção | Quando |

## Bordas e lacunas
O que ainda não está documentado e precisa de decisão antes do teste.

## Fora de escopo
O que não pertence a esta classe.
```

A coluna **Teste proposto** já traz o nome do método. O `@DisplayName`
sai do próprio cenário, em português.

## Decisões tomadas

As lacunas que existiam foram fechadas antes da fase 0:

1. **Itens:** no máximo uma entre `CONSUMABLE`, `EQUIPPABLE` e `KEY_ITEM`.
   Ver [Item](Item.md).
2. **Inventory:** limite de slots negativo lança
   `IllegalArgumentException`; zero é válido e recusa qualquer item. Ver
   [Inventory](Inventory.md).
3. **Nulos e quantidades:** `countOf`, `contains` e as operações do
   `Player` recusam item nulo e quantidade menor ou igual a zero com
   `IllegalArgumentException`.
4. **Valores não finitos:** `Life`, `Damage` e `Multiplier` recusam `NaN` e
   infinito com `IllegalArgumentException`. Ver [Attributes](Attributes.md).
5. **Alvo e efeito nulos:** `Entity.attack(null)` e
   `Entity.applyEffect(null)` lançam `NullPointerException`;
   `clearEffect()` é o jeito de remover um efeito. Ver [Entity](Entity.md).
6. **Campos do item:** id, nome, descrição e tipo são obrigatórios e
   lançam `NullPointerException` quando nulos.

Continuam em aberto apenas:

- dano ou regeneração negativos nos atributos
  ([Attributes](Attributes.md));
- o nome padrão de uma subclasse anônima de `Entity`
  ([Entity](Entity.md)).

Enquanto a decisão não vier, esses dois comportamentos **não viram
teste**.

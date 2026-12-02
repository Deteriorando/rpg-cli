# Classes e criação de entidades — especificação para testes

## O que as classes fazem

`Classes` é o enum com as cinco classes do jogo. Cada constante guarda
um id, um nome e **dois** conjuntos de atributos: um para o jogador e
outro para o inimigo.

`ClassStats` é o record que carrega vida, dano e multiplicador de um
conjunto.

`Enemy` é a entidade do inimigo. Ela usa os `enemyStats` da classe e
não tem inventário. O `Player` é coberto em [Player](Player.md).

As regras estão em [Sistema de entidade](../core/EntitySystem.md).

## Valores atuais

| Classe | Id | Nome | Jogador (vida, dano, multiplicador) | Inimigo (vida, dano, multiplicador) |
|--------|----|------|-------------------------------------|-------------------------------------|
| `HUMAN` | 1 | Human | 1500, 33.4, 5 | 1500, 33.4, 5 |
| `WIZARD` | 2 | Wizard | 2200, 40, 3 | 2200, 40, 3 |
| `WITCH` | 3 | Witch | 2200, 40, 4 | 2200, 40, 4 |
| `WARRIOR` | 4 | Warrior | 1820, 45, 3 | 1820, 55, 3 |
| `BERSEKER` | 5 | Berserk | 1720, 27, 6 | 1720, 36.7, 6 |

A tabela é o contrato visível hoje. Valores podem mudar por decisão de
balanceamento, mas o teste deve nascer da regra: todos os conjuntos
precisam caber nas faixas de [Attributes](Attributes.md).

## Comportamento esperado

### `Classes`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Percorrer todas as classes | cada uma tem id maior ou igual a zero e nome não vazio | `everyClassHasAnIdAndAName` |
| Comparar os ids | não há id repetido | `classIdsAreUnique` |
| Conferir os conjuntos de cada classe | vida entre 820 e 2200, dano entre 10 e 120, multiplicador entre 1 e 10 | `classStatsStayInsideTheAttributeRanges` |
| Comparar jogador e inimigo de HUMAN, WIZARD e WITCH | os dois conjuntos são iguais | `humanWizardAndWitchUseTheSameStatsForPlayerAndEnemy` |
| Comparar jogador e inimigo de WARRIOR | o dano do inimigo é diferente do dano do jogador | `warriorUsesDifferentStatsForPlayerAndEnemy` |
| Comparar jogador e inimigo de BERSEKER | o dano do inimigo é diferente do dano do jogador | `berserkerUsesDifferentStatsForPlayerAndEnemy` |

Para percorrer o enum sem `for` na conferência, use
`@ParameterizedTest` com `@EnumSource(Classes.class)`: cada classe vira
uma execução e o teste continua com uma única asserção.

### `ClassStats`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com vida, dano e multiplicador | os acessores devolvem os três valores | `classStatsExposesLifeDamageAndMultiplier` |

`ClassStats` é um record sem validação própria. Um conjunto inválido só
é recusado quando vira uma `Entity`, porque aí passa por `Life`,
`Damage` e `Multiplier`. Não teste `ClassStats` como se ele validasse
faixas.

### `Enemy`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar um inimigo de uma classe | vida, dano e multiplicador vêm dos `enemyStats` da classe | `enemyUsesTheEnemyStatsOfItsClass` |
| Criar `new Enemy(Classes.WARRIOR, "Goblin")` | dano 55, e não 45 do jogador | `enemyUsesTheEnemyDamageOfWarrior` |
| Criar sem nome (`null`) | nome `"Enemy"` | `enemyWithoutNameUsesTheJavaClassName` |
| Criar com nome | mantém o nome informado | `enemyKeepsTheGivenName` |
| Criar com classe nula | `NullPointerException` | `enemyWithoutClassIsRejected` |

## Erros e validações

| Entrada | Exceção | Quando |
|---------|---------|--------|
| classe nula em `new Enemy(...)` | `NullPointerException` | antes de criar a entidade |
| `ClassStats` com valor fora da faixa | `IllegalArgumentException` | ao criar a entidade que usa o conjunto |

As validações do construtor de `Classes` (id negativo, nome nulo,
estatísticas nulas) existem no código, mas o enum é fixo: não há como
construir uma constante inválida sem reflexão. Não vale a pena testar
esses ramos por reflexão; o valor do teste está nos dados das cinco
constantes.

## Bordas e lacunas

1. **Balanceamento:** os números da tabela podem mudar de propósito. O
   teste deve conferir **faixas** e **relações** (Warrior e Berserker
   diferentes), não cada número isolado, para não quebrar a cada ajuste.
   Se quiser fixar os valores atuais, faça isso em um teste separado e
   assuma que ele muda junto com o balanceamento.
2. **Nome do Berserker:** a constante se chama `BERSEKER` e o nome
   exibido é `"Berserk"`. O teste deve usar o nome exibido, não a
   grafia da constante.
3. **`Enemy` sem inventário:** não existe método de inventário na
   classe. Não há o que testar além da ausência na API pública.

## Fora de escopo

- Combate, ataque e regeneração: pertencem à [Entity](Entity.md).
- Inventário e operações do jogador: pertencem ao [Player](Player.md).
- Sorteio de classe e nome em cada combate: pertence ao
  `ConfigureEnemy`, que ainda não tem documento de teste.

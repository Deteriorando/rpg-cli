# Entity — especificação para testes

## O que as classes fazem

`Entity` é a base abstrata dos personagens. Ela guarda nome, vida, dano,
multiplicador, classe, efeito ativo, recarga de regeneração e o sorteio
de chances. Também concentra as regras de ataque e regeneração.

Ao redor dela ficam quatro peças pequenas:

| Peça | Responsabilidade |
|------|------------------|
| `ChanceRoller` | sorteia se uma chance em porcentagem aconteceu |
| `RegenCooldown` | conta os turnos até a regeneração voltar |
| `Effect` | guarda um fator que reduz o dano recebido |
| `AttackResult` | leva para a tela o dano final e se foi crítico |

As regras estão em [Sistema de entidade](../core/EntitySystem.md). Os
atributos têm documento próprio em [Attributes](Attributes.md), e os
valores iniciais de cada classe em [Classes](Classes.md).

## Criação

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com vida, dano, classe e multiplicador válidos | getters devolvem os valores informados | `entityKeepsTheAttributesGivenOnCreation` |
| Criar com classe nula | `NullPointerException` | `nullClassIsRejectedOnCreation` |
| Criar com sorteio nulo pelo construtor protegido | `NullPointerException` | `nullChanceRollerIsRejectedOnCreation` |
| Criar com vida fora da faixa | `IllegalArgumentException` | `invalidLifeIsRejectedOnCreation` |
| Criar sem nome | usa o nome simples da classe Java | `entityWithoutNameUsesTheJavaClassName` |
| Criar com nome informado | mantém o nome | `givenNameIsKept` |

O construtor protegido que recebe `ChanceRoller` existe para o teste
entregar um sorteio fixo. Use uma subclasse concreta de `Entity` no
próprio pacote `dete.org.core.entity`.

## Ataque

O dano base sai de `getDamage().getValue()`. O sorteio decide se o
crítico acontece; se acontecer, o dano é multiplicado por
`getMultiplier().getValue()`. Depois, se o alvo tiver efeito, o efeito
reduz o dano e é consumido. Por fim, o dano é tirado da vida do alvo.

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Sorteio devolve `false` | dano igual ao dano base; `critical` falso | `attackDealsBaseDamageWhenTheRollMisses` |
| Sorteio devolve `true` | dano igual ao dano base vezes o multiplicador; `critical` verdadeiro | `attackMultipliesDamageWhenTheRollHits` |
| Conferir a chance pedida ao sorteio | `roll(30)` | `attackAsksTheRollerForThirtyPercent` |
| Alvo com efeito de 0.85 | dano final é o dano do ataque vezes 0.85 | `attackAppliesTheTargetEffect` |
| Crítico e efeito juntos | dano final é base × multiplicador × efeito | `attackCombinesCriticalAndEffect` |
| Atacar o mesmo alvo duas vezes com efeito | o efeito só reduz o primeiro ataque | `attackConsumesTheTargetEffectOnlyOnce` |
| Dano maior que a vida restante | vida do alvo vira 0 | `attackNeverLeavesTargetLifeBelowZero` |
| Dano 100 em alvo com 10 de vida | `AttackResult.damage()` continua 100, mesmo tendo tirado só 10 | `attackResultReportsTheFullDamageEvenWhenItOverkills` |
| Atacar alvo já com vida 0 | vida continua 0; o resultado ainda é devolvido | `attackAgainstADeadTargetKeepsLifeAtZero` |

O `AttackResult` não informa quanto de vida foi realmente perdido; ele
informa o dano calculado. Essa diferença é visível no caso de overkill.

## Regeneração

O valor base pode ser multiplicado pelo multiplicador (30% de chance) e
é somado à vida, que nunca passa do máximo. O retorno é sempre o valor
**calculado**, não o tanto que a vida realmente subiu.

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Sorteio devolve `false` | vida sobe o valor base; retorno é o valor base | `regenerationAddsTheValueWhenTheRollMisses` |
| Sorteio devolve `true` | vida sobe o valor base vezes o multiplicador; retorno é o valor multiplicado | `regenerationMultipliesTheValueWhenTheRollHits` |
| Conferir a chance pedida ao sorteio | `roll(30)` | `regenerationAsksTheRollerForThirtyPercent` |
| Vida já no máximo | vida continua 2200, mas o retorno é o valor calculado | `regenerationReturnsTheCalculatedValueEvenWhenLifeIsCapped` |
| Cura que passaria do máximo | vida para em 2200 | `regenerationNeverRaisesLifeAboveTheMaximum` |

## Efeito

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Aplicar um `Effect` | `hasEffect()` verdadeiro e `getEffect()` devolve o efeito | `applyEffectMakesItActive` |
| Limpar o efeito | `hasEffect()` falso e `getEffect()` nulo | `clearEffectRemovesTheActiveEffect` |
| Aplicar um efeito sobre outro | o novo substitui o anterior | `applyingANewEffectReplacesThePreviousOne` |
| `Effect.apply(100)` com fator 0.85 | devolve 85 | `effectApplyMultipliesTheBaseValue` |
| `Effect.toString()` | devolve o nome do efeito | `effectToStringReturnsItsName` |

## Recarga da regeneração

`RegenCooldown` é uma peça separada, mas o comportamento é exposto pela
`Entity` por `canRegenerate`, `triggerRegenCooldown`, `updateCooldowns`,
`resetCooldowns` e `getRegenCooldown`.

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Recém-criada | regeneração disponível e contador 0 | `newEntityCanRegenerate` |
| Acionar a recarga | indisponível e contador 4 | `triggerRegenCooldownBlocksRegenerationForFourTurns` |
| Avançar 4 turnos | volta a ficar disponível | `regenerationReturnsAfterFourTurns` |
| Avançar mais um turno depois de voltar | contador continua 0, nunca negativo | `updateCooldownsNeverMakesTheCounterNegative` |
| Chamar `resetCooldowns` com recarga ativa | volta a ficar disponível imediatamente | `resetCooldownsMakesRegenerationAvailableAgain` |

## Alterações depois da criação

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| `setLife(-1)` | vida vira 0 | `setLifeClampsNegativeToZero` |
| `setLife(2500)` | vida vira 2200 | `setLifeClampsAboveMaximum` |
| `setDamage(9)` | `IllegalArgumentException` | `setDamageBelowMinimumThrows` |
| `setDamage(121)` | dano vira 120 | `setDamageAboveMaximumIsClamped` |
| `setMultiplier(0.9)` | `IllegalArgumentException` | `setMultiplierBelowMinimumThrows` |
| `setMultiplier(11)` | multiplicador vira 10 | `setMultiplierAboveMaximumIsClamped` |
| `setEntityClass(null)` | `NullPointerException` | `setEntityClassNullThrows` |
| `isAlive()` com vida 1 | `true` | `isAliveIsTrueWhileLifeIsAboveZero` |
| `isAlive()` com vida 0 | `false` | `isAliveIsFalseAtZeroLife` |

## `ChanceRoller`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| `roll(0)` | sempre `false` | `chanceRollerAlwaysMissesAtZero` |
| `roll(100)` | sempre `true` | `chanceRollerAlwaysHitsAtOneHundred` |
| `roll(-1)` ou `roll(101)` | `IllegalArgumentException` | `chanceRollerRejectsValuesOutsideZeroToOneHundred` |

Não teste `roll(30)` com o sorteio real: ele passa "na maioria das
vezes" e não serve como teste. O caminho de 30% é testado com um
`ChanceRoller` fixo dentro da `Entity`.

## `AttackResult`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com dano 33.4 e crítico `true` | os dois valores são devolvidos pelos acessores | `attackResultKeepsDamageAndCriticalFlag` |

## Erros e validações

| Entrada | Exceção | Quando |
|---------|---------|--------|
| classe nula | `NullPointerException` | construtor e `setEntityClass` |
| sorteio nulo | `NullPointerException` | construtor protegido |
| vida, dano ou multiplicador fora da faixa | `IllegalArgumentException` | construtor |
| dano abaixo do mínimo em `setDamage` | `IllegalArgumentException` | alteração |
| multiplicador abaixo do mínimo em `setMultiplier` | `IllegalArgumentException` | alteração |

## Como testar sem sorte

```java
final class FixedChanceRoller extends ChanceRoller {
    private final boolean result;
    private int lastChance;

    FixedChanceRoller(boolean result) {
        this.result = result;
    }

    @Override
    public boolean roll(int chancePercent) {
        this.lastChance = chancePercent;
        return result;
    }

    int getLastChance() {
        return lastChance;
    }
}
```

Crie também uma subclasse concreta de `Entity` no pacote
`dete.org.core.entity` para acessar o construtor protegido que recebe o
sorteio. Não use aleatoriedade real em nenhum teste desta classe.

## Bordas e lacunas

1. **`attack(null)`:** o método acessa o alvo sem validar e lança
   `NullPointerException`. Não está documentado; decidir antes de
   testar.
2. **`applyEffect(null)`:** limpa o efeito ativo, porque `hasEffect`
   confere se o campo é nulo. Não é uma regra escrita; decidir se deve
   ser proibido.
3. **Dano negativo no ataque:** `takeDamage` com valor negativo aumenta
   a vida do alvo. Não testar até decidir se o ataque deve recusar dano
   negativo.
4. **Valores não finitos:** `NaN` e `Infinity` atravessam os atributos
   sem validação. Ver [Attributes](Attributes.md).
5. **Nome de classe anônima:** se o teste criar `new Entity(...) { }`, o
   nome padrão é a string vazia, e não o nome de uma classe. Prefira uma
   subclasse nomeada quando o teste depender do nome.

## Fora de escopo

- Valores iniciais de cada classe: pertencem a [Classes](Classes.md).
- Inventário e operações do jogador: pertencem ao [Player](Player.md).
- Textos de combate na tela: pertencem à `view`.

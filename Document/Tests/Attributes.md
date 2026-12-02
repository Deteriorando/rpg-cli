# Atributos — especificação para testes

## O que as classes fazem

`Life`, `Damage` e `Multiplier` são os três atributos numéricos de uma
entidade. Cada um guarda o próprio valor e conhece o próprio intervalo
válido. Nenhum deles conhece terminal, inventário ou combate.

A diferença mais importante está entre **criar** e **alterar**:

- na criação, o valor precisa estar dentro do intervalo;
- depois, `Life` corta para os limites, enquanto `Damage` e `Multiplier`
  recusam abaixo do mínimo e cortam acima do máximo.

As regras estão em [Sistema de entidade](../core/EntitySystem.md).

## Intervalos

| Atributo | Mínimo | Máximo | Constante |
|----------|--------|--------|-----------|
| `Life` | 820 | 2200 | `820` e `2200` |
| `Damage` | 10 | 120 | `10` e `120` |
| `Multiplier` | 1 | 10 | `1` e `10` |

Os limites são inclusivos: 820, 2200, 10, 120, 1 e 10 são aceitos.

## `Life`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com 820 ou 2200 | aceito | `lifeAcceptsTheMinimumAndMaximumOnCreation` |
| Criar com 819 ou 2201 | `IllegalArgumentException` | `lifeOutsideTheRangeIsRejectedOnCreation` |
| `setValue(-1)` depois de criada | vida vira 0 | `lifeSetterClampsNegativeToZero` |
| `setValue(2500)` depois de criada | vida vira 2200 | `lifeSetterClampsValuesAboveMaximum` |
| `setValue(500)` depois de criada | vida vira 500; o mínimo 820 só vale na criação | `lifeSetterAllowsValuesBelowTheCreationMinimum` |
| `takeDamage` maior que a vida atual | vida fica em 0, nunca negativa | `takeDamageNeverLeavesLifeBelowZero` |
| `regenerate` acima do máximo | vida para em 2200 | `regenerateNeverExceedsMaximumLife` |
| `getMaxValue()` | devolve 2200 | `lifeReportsItsMaximumValue` |
| Criar com `NaN` ou infinito | `IllegalArgumentException` | `lifeRejectsNonFiniteValuesOnCreation` |
| `setValue(NaN)` ou `setValue(infinito)` | `IllegalArgumentException` | `lifeSetterRejectsNonFiniteValues` |

## `Damage`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com 10 ou 120 | aceito | `damageAcceptsTheMinimumAndMaximumOnCreation` |
| Criar com 9 ou 121 | `IllegalArgumentException` | `damageOutsideTheRangeIsRejectedOnCreation` |
| `setValue(9)` depois de criado | `IllegalArgumentException` | `damageSetterRejectsValuesBelowMinimum` |
| `setValue(121)` depois de criado | dano vira 120 | `damageSetterClampsValuesAboveMaximum` |
| `setValue(50)` depois de criado | dano vira 50 | `damageSetterAcceptsValuesInsideTheRange` |
| Criar com `NaN` ou infinito | `IllegalArgumentException` | `damageRejectsNonFiniteValuesOnCreation` |
| `setValue(NaN)` ou `setValue(infinito)` | `IllegalArgumentException` | `damageSetterRejectsNonFiniteValues` |

## `Multiplier`

| Cenário | Resultado esperado | Teste proposto |
|---------|--------------------|----------------|
| Criar com 1 ou 10 | aceito | `multiplierAcceptsTheMinimumAndMaximumOnCreation` |
| Criar com 0.9 ou 10.1 | `IllegalArgumentException` | `multiplierOutsideTheRangeIsRejectedOnCreation` |
| `setValue(0.9)` depois de criado | `IllegalArgumentException` | `multiplierSetterRejectsValuesBelowMinimum` |
| `setValue(11)` depois de criado | multiplicador vira 10 | `multiplierSetterClampsValuesAboveMaximum` |
| `setValue(3)` depois de criado | multiplicador vira 3 | `multiplierSetterAcceptsValuesInsideTheRange` |
| Criar com `NaN` ou infinito | `IllegalArgumentException` | `multiplierRejectsNonFiniteValuesOnCreation` |
| `setValue(NaN)` ou `setValue(infinito)` | `IllegalArgumentException` | `multiplierSetterRejectsNonFiniteValues` |

## Erros e validações

| Entrada | Exceção | Quando |
|---------|---------|--------|
| valor não finito (`NaN` ou infinito) no construtor | `IllegalArgumentException` | ao criar o atributo |
| valor não finito (`NaN` ou infinito) no setter | `IllegalArgumentException` | ao alterar |
| valor fora do intervalo no construtor | `IllegalArgumentException` | ao criar o atributo |
| `Damage.setValue` abaixo de 10 | `IllegalArgumentException` | ao alterar |
| `Multiplier.setValue` abaixo de 1 | `IllegalArgumentException` | ao alterar |
| `Life.setValue` abaixo de 0 | nenhuma; vira 0 | ao alterar |

`Life` nunca lança exceção depois de criada. Esse é o ponto que mais
confunde: vida pode ficar abaixo de 820 durante o jogo, mas não pode
**nascer** abaixo de 820.

## Bordas e lacunas

1. **Dano ou regeneração negativos:** `Life.takeDamage(-10)` aumenta a
   vida e `Life.regenerate(-10)` diminui. Não é uma regra documentada;
   não testar até decidir se valores negativos são válidos.
2. **Campos `protected`:** `value`, `minValue` e `maxValue` são
   protegidos. O teste deve usar só os métodos públicos; não acesse os
   campos diretamente, mesmo estando no mesmo pacote.

## Fora de escopo

- Como a `Entity` usa os atributos no ataque e na regeneração:
  pertence à [Entity](Entity.md).
- De onde vêm os valores iniciais de cada classe: pertence a
  [Classes](Classes.md).

# Testes no projeto

Este documento explica como escrever, organizar e rodar testes
automatizados neste projeto, e como a IA deve ajudar a criá-los.
Os exemplos usam as classes reais `Inventory` e `Entity`.

## O que é um teste

Um teste é um código que confere se outro código faz o que deveria.
Você descreve o resultado esperado, o computador roda o código e diz
se bateu ou não. Todo teste tem três partes:

1. **Preparar:** criar o que a situação precisa.
2. **Executar:** chamar o código que está sendo testado.
3. **Conferir:** comparar o resultado com o esperado.

Se a conferência falha, o teste mostra o que era esperado e o que
chegou. Se passa, nada é mostrado. Por isso o teste é uma forma de
mexer no código sem medo: se algo quebrou, você descobre na hora.

## Situação atual

- O `pom.xml` ainda não tem biblioteca de testes.
- O único arquivo em `src/test/java` é o `Tests1.java`, um programa
  comum com `main`. Ele não confere nada sozinho: alguém precisa
  olhar a saída.

O primeiro passo é preparar o Maven.

## Preparar o Maven

Adicione o JUnit como dependência de teste e o plugin que roda os
testes. O projeto já tem uma seção `<build><plugins>` (com o
`maven-jar-plugin`), então o plugin novo entra ao lado dele.

```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>6.1.3</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<!-- dentro de <build><plugins> -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.5.5</version>
</plugin>
```

- O JUnit 6 exige Java 17 ou mais novo, e o projeto usa Java 25.
- As versões acima eram as mais recentes encontradas ao escrever este
  documento. Confira no Maven Central antes de usar.
- O Surefire precisa ser da série 3.x para rodar o JUnit 6.

Para rodar:

```
mvn test                        # todos os testes
mvn -Dtest=InventoryTest test   # só uma classe de teste
```

## Onde ficam os testes

Os testes ficam em `src/test/java`, **no mesmo pacote** da classe
testada. Cada classe de teste se chama `<Classe>Test`.

```
src/test/java/dete/org/core/
├── inventory/InventoryTest.java    # testa Inventory
└── entity/EntityTest.java          # testa Entity
```

Seguindo a regra 8 do [guia de IA](IA.md), testes de uma feature
ficam na pasta da feature.

## Como escrever um teste

- **Um comportamento por teste.** Se o nome precisar de "e", são dois
  testes.
- **O nome diz o que o jogo faz**, em inglês e em camelCase, como o
  resto do código: `removingMoreThanOwnedThrowsAndChangesNothing`.
- **`@DisplayName` em português** descreve o teste para quem lê o
  relatório. Ele substitui o Javadoc nos métodos de teste.
- **Javadoc na classe de teste**, dizendo o que ela confere e em qual
  documento estão as regras.
- **Nomes completos nas variáveis**, como em qualquer código do projeto
  (regra 5 do guia de IA).
- **Sem lógica no teste.** Evite `if` e `for` na parte de conferir. O
  teste deve ser tão simples que não precise de teste.
- **Independente:** um teste nunca depende de outro ter rodado antes.
  Cada um cria o que precisa (`@BeforeEach`).
- **Rápido:** milissegundos, para rodar o tempo todo.
- **Só o comportamento público.** Não teste métodos `private`.

## De onde vêm os testes

Os testes nascem **das regras documentadas** (`Inventory.md`,
`Items.md`), e não de ler o código e confirmar o que ele faz. Se o
teste só confirma o código atual, um bug existente vira
"comportamento esperado".

| Regra em `Inventory.md` | Teste |
|-------------------------|-------|
| Empilhamento e transbordo | `stackableItemsFillTheCurrentSlotAndSpillOverToANewOne` |
| Adição atômica | `addingMoreThanFitsThrowsAndChangesNothing` |
| `canAdd` não altera nada | `canAddReportsWithoutChangingTheInventory` |
| Remove primeiro os slots mais recentes | `removeItemConsumesNewestSlotsFirstAndDeletesEmptySlots` |
| Remoção atômica | `removingMoreThanOwnedThrowsAndChangesNothing` |
| Nulo e quantidade inválida | `nullItemOrNonPositiveQuantityThrowsIllegalArgumentException` |
| Não empilhável: um slot por unidade | `unstackableItemsUseOneSlotPerUnit` |
| Mesmo id é o mesmo item | `sameIdMeansSameItemEvenForDifferentInstances` |
| Slots somente leitura | `slotListIsReadOnlyForOutsideCode` |

## Exemplo real: Inventory

O inventário é determinístico: o mesmo passo a passo dá sempre o
mesmo resultado. É o melhor lugar para começar.

```java
package dete.org.core.inventory;

import dete.org.core.entity.Entity;
import dete.org.core.inventory.exceptions.InventoryFullException;
import dete.org.core.inventory.items.HealthPotion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Confere as regras do inventário descritas em Document/Inventory.md. */
class InventoryTest {

    private static final int TWO_SLOTS = 2;

    private Inventory inventory;
    private HealthPotion healthPotion; // pilha de até 10

    @BeforeEach
    void createEmptyInventoryAndPotion() {
        inventory = new Inventory(TWO_SLOTS);
        healthPotion = new HealthPotion(80);
    }

    @Test
    @DisplayName("Itens empilháveis completam o slot e transbordam para um novo")
    void stackableItemsFillTheCurrentSlotAndSpillOverToANewOne() {
        inventory.addItem(healthPotion, 6);
        inventory.addItem(healthPotion, 8);

        assertEquals(2, inventory.getSlots().size());
        assertEquals(10, inventory.getSlots().get(0).getQuantity());
        assertEquals(4, inventory.getSlots().get(1).getQuantity());
        assertEquals(14, inventory.countOf(healthPotion));
    }

    @Test
    @DisplayName("Adicionar mais do que cabe lança exceção e não altera nada")
    void addingMoreThanFitsThrowsAndChangesNothing() {
        inventory.addItem(healthPotion, 6);

        assertThrows(InventoryFullException.class,
                () -> inventory.addItem(healthPotion, 20));

        assertEquals(6, inventory.countOf(healthPotion));
        assertEquals(1, inventory.getSlots().size());
        assertEquals(6, inventory.getSlots().get(0).getQuantity());
    }

    @Test
    @DisplayName("canAdd só informa se cabe, sem alterar o inventário")
    void canAddReportsWithoutChangingTheInventory() {
        inventory.addItem(healthPotion, 6);

        assertTrue(inventory.canAdd(healthPotion, 14));
        assertFalse(inventory.canAdd(healthPotion, 15));
        assertEquals(6, inventory.countOf(healthPotion));
    }

    @Test
    @DisplayName("A remoção consome os slots mais recentes e apaga os vazios")
    void removeItemConsumesNewestSlotsFirstAndDeletesEmptySlots() {
        inventory.addItem(healthPotion, 14); // slots: 10 e 4

        inventory.removeItem(healthPotion, 6);

        assertEquals(1, inventory.getSlots().size());
        assertEquals(8, inventory.getSlots().get(0).getQuantity());
    }

    @Test
    @DisplayName("Remover mais do que o jogador tem lança exceção e não altera nada")
    void removingMoreThanOwnedThrowsAndChangesNothing() {
        inventory.addItem(healthPotion, 4);

        assertThrows(IllegalStateException.class,
                () -> inventory.removeItem(healthPotion, 5));

        assertEquals(4, inventory.countOf(healthPotion));
    }

    @Test
    @DisplayName("Item nulo ou quantidade menor ou igual a zero lança IllegalArgumentException")
    void nullItemOrNonPositiveQuantityThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> inventory.addItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> inventory.addItem(healthPotion, 0));
        assertThrows(IllegalArgumentException.class, () -> inventory.removeItem(healthPotion, -1));
    }

    @Test
    @DisplayName("Item não empilhável ocupa um slot por unidade")
    void unstackableItemsUseOneSlotPerUnit() {
        Item sword = unstackableItem("SWORD");

        inventory.addItem(sword, 2);

        assertEquals(2, inventory.getSlots().size());
        assertEquals(1, inventory.getSlots().get(0).getQuantity());
        assertThrows(InventoryFullException.class, () -> inventory.addItem(sword, 1));
    }

    @Test
    @DisplayName("Mesmo id é o mesmo item, mesmo em instâncias diferentes")
    void sameIdMeansSameItemEvenForDifferentInstances() {
        inventory.addItem(new HealthPotion(30), 5);
        inventory.addItem(new HealthPotion(50), 5);

        assertEquals(1, inventory.getSlots().size());
        assertEquals(10, inventory.getSlots().get(0).getQuantity());
    }

    @Test
    @DisplayName("Quem está fora do inventário não consegue alterar a lista de slots")
    void slotListIsReadOnlyForOutsideCode() {
        inventory.addItem(healthPotion, 1);

        assertThrows(UnsupportedOperationException.class,
                () -> inventory.getSlots().clear());
    }

    private static Item unstackableItem(String itemId) {
        return new Item(itemId, "Espada", "Item de teste.", ItemType.TOOL, 1) {
            @Override
            public void use(Entity user) { }
        };
    }
}
```

## Exemplo real: Entity e a aleatoriedade

O `Entity` sorteia críticos com 30% de chance (`attack` e
`regeneration`). Um teste não pode depender de sorte, então há três
técnicas, da mais simples à mais forte:

1. **Conferir os dois resultados possíveis.** O teste aceita o dano
   base ou o dano crítico, e confere que a vida do alvo diminuiu
   exatamente pelo valor que o ataque informou. Funciona sempre,
   qualquer que seja o sorteio.
2. **Repetir.** `@RepeatedTest(100)` roda o teste muitas vezes, para os
   dois ramos do sorteio serem exercitados.
3. **Controlar o sorteio.** Entregar o gerador de números de fora, em
   vez de a classe criar o próprio, permite escolher "crítico" ou
   "normal" em cada teste. A `Entity` já aceita um `ChanceRoller` em um
   construtor protegido; o teste fica no mesmo pacote `dete.org.core.entity`
   e entrega uma subclasse com o resultado que quiser.

Os testes abaixo usam as técnicas 1 e 2.

```java
package dete.org.core.entity;

import dete.org.core.controller.Effect;
import dete.org.core.dto.AttackResult;
import dete.org.core.entity.entities.Enemy;
import dete.org.core.entity.entities.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Confere as regras de combate, vida e recuperação da Entity. */
class EntityTest {

    private static final double DELTA = 1e-9;
    private static final double BASE_DAMAGE = Classes.HUMAN.getPlayerStats().damage();
    private static final double CRITICAL_DAMAGE =
            BASE_DAMAGE * Classes.HUMAN.getPlayerStats().multiplier();
    private static final double HALF_DAMAGE_EFFECT = 0.5;
    private static final int REGEN_COOLDOWN_TURNS = 4;

    @Test
    @DisplayName("Vida abaixo do mínimo é recusada na criação")
    void lifeBelowTheMinimumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Entity(100, 33.4, Classes.HUMAN, 5) { });
    }

    @Test
    @DisplayName("Classe nula é recusada na criação")
    void nullClassIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Entity(1500, 33.4, null, 5) { });
    }

    @Test
    @DisplayName("A recuperação começa disponível e bloqueia depois de usada")
    void regenerationCooldownStartsAvailableAndBlocksAfterBeingTriggered() {
        Enemy goblin = new Enemy(Classes.HUMAN, "Goblin");
        assertTrue(goblin.canRegenerate());

        goblin.triggerRegenCooldown();

        assertFalse(goblin.canRegenerate());
        assertEquals(REGEN_COOLDOWN_TURNS, goblin.getRegenCooldown());
    }

    @Test
    @DisplayName("A recuperação volta depois de 4 turnos e o contador não fica negativo")
    void regenerationCooldownReturnsAfterFourTurnsAndNeverGoesNegative() {
        Enemy goblin = new Enemy(Classes.HUMAN, "Goblin");
        goblin.triggerRegenCooldown();

        for (int turn = 0; turn < REGEN_COOLDOWN_TURNS; turn++) {
            goblin.updateCooldowns();
        }
        assertTrue(goblin.canRegenerate());

        goblin.updateCooldowns();
        assertEquals(0, goblin.getRegenCooldown());
    }

    @RepeatedTest(100)
    @DisplayName("O ataque causa o dano base ou o crítico e tira esse valor da vida do alvo")
    void attackDealsBaseOrCriticalDamageAndSubtractsItFromTargetLife() {
        Player attacker = new Player(Classes.HUMAN, "Dete");
        Enemy target = new Enemy(Classes.HUMAN, "Goblin");
        double lifeBeforeAttack = target.getLife().getValue();

        AttackResult attackResult = attacker.attack(target);

        double expectedDamage = attackResult.critical() ? CRITICAL_DAMAGE : BASE_DAMAGE;
        assertEquals(expectedDamage, attackResult.damage(), DELTA);
        assertEquals(lifeBeforeAttack - expectedDamage, target.getLife().getValue(), DELTA);
    }

    @RepeatedTest(100)
    @DisplayName("Um efeito defensivo reduz o dano e é consumido no ataque")
    void defensiveEffectReducesTheDamageAndIsConsumed() {
        Player attacker = new Player(Classes.HUMAN, "Dete");
        Enemy target = new Enemy(Classes.HUMAN, "Goblin");
        target.applyEffect(new Effect("Defesa", HALF_DAMAGE_EFFECT));

        AttackResult attackResult = attacker.attack(target);

        double damageWithoutEffect = attackResult.critical() ? CRITICAL_DAMAGE : BASE_DAMAGE;
        assertEquals(damageWithoutEffect * HALF_DAMAGE_EFFECT, attackResult.damage(), DELTA);
        assertFalse(target.hasEffect());
    }

    @Test
    @DisplayName("A regeneração nunca passa da vida máxima")
    void regenerationNeverRaisesLifeAboveTheMaximum() {
        Player player = new Player(Classes.HUMAN, "Dete");
        double maximumLife = player.getLife().getMaxValue();
        player.setLife(maximumLife - 10);

        player.regeneration(80);

        assertEquals(maximumLife, player.getLife().getValue(), DELTA);
    }
}
```

## Testes de snapshot (a tela)

O `CombatTuiRenderer.render` recebe o estado do combate e o tamanho do
terminal e devolve um texto. Um teste de **snapshot** guarda esse
texto uma vez e, depois, confere que ele continua igual.

- Os textos guardados ficam em `src/test/resources/snapshots/`, um
  arquivo por situação (modo do combate, largura, altura).
- Se um snapshot falha, **uma pessoa decide** se a tela mudou de
  propósito. A IA nunca troca o texto guardado só para o teste passar.
- Esses testes são a rede de segurança para reorganizar o desenho do
  terminal: a tela precisa continuar idêntica.

## Regras para a IA

1. **O teste nasce da regra documentada**, não da leitura do código.
   Se a regra não está escrita, pergunte antes de inventar.
2. **O teste precisa conseguir falhar.** Depois de escrever, quebre o
   código de propósito (por exemplo, troque um `>` por `>=`) e confirme
   que algum teste falha. Depois desfaça a quebra.
3. **Todo bug corrigido ganha um teste** que falhava antes da correção.
4. **Nunca mude o código do jogo para o teste passar** sem avisar. Se o
   código parece errado, informe o achado.
5. **Nunca atualize um snapshot sem aprovação.**
6. **Aleatoriedade:** use as técnicas da seção acima. Nunca deixe um
   teste que passa "na maioria das vezes".
7. **Nomes e Javadoc seguem o guia de IA:** nomes completos,
   `@DisplayName` nos testes, Javadoc na classe de teste.
8. **Relatar o que não foi testado.** Ao entregar, diga quais regras
   ficaram sem teste.

## O que testar primeiro

| Prioridade | O quê | Por quê |
|------------|-------|---------|
| 1 | `Inventory` | Regras claras, sem sorteio e sem terminal |
| 2 | Validações do `Item` | Combinações proibidas de propriedades (`Items.md`) |
| 3 | `Life`, `Damage` e `Multiplier` | Faixas de valores válidos |
| 4 | `Player` (inventário) | `dropItem` confere `NON_DROPPABLE` antes da quantidade |
| 5 | `Entity` | Combate, com as técnicas de aleatoriedade |
| 6 | Snapshot do `CombatTuiRenderer` | Rede de segurança para o desenho |

## Checklist

- [ ] O teste nasce de uma regra documentada.
- [ ] Um comportamento por teste, com nome completo e `@DisplayName`.
- [ ] Preparar, executar e conferir, sem `if` ou `for` na conferência.
- [ ] Independente dos outros testes e rápido.
- [ ] O teste falha quando o código é quebrado de propósito.
- [ ] Nenhuma dependência de sorte.
- [ ] Nenhum código do jogo alterado sem aviso.
- [ ] `mvn test` passa.

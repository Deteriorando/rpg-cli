# Escrita de código no projeto

Este documento mostra **como escrever código neste projeto**, usando
trechos reais das classes `Inventory` e `Entity`. Ele aplica as regras
do [guia de IA](IA.md) a código de verdade: os exemplos abaixo são
modelos para seguir.

Como ler os exemplos:

- **Modelo:** já está bom, siga o mesmo padrão.

## 1. O código se lê de cima para baixo

Quem lê o arquivo deve entender o que acontece sem abrir outro. Um bom
nome faz o trabalho de um comentário. É o que o `Inventory` faz na
verificação de espaço:

```java
private boolean isStackable(Item item) {
    return item.hasProperty(ItemProperties.STACKABLE);
}

private int stackLimit(Item item) {
    return isStackable(item) ? item.getMaxStackSize() : 1;
}

private int spaceLeft(InventorySlot slot) {
    return stackLimit(slot.item) - slot.quantity;
}

private boolean isSameItem(InventorySlot slot, Item item) {
    return slot.item.getId().equals(item.getId());
}
```

**Modelo.** Cada método tem uma linha, faz uma coisa e o nome diz qual.
Quem lê `spaceLeft(slot)` não precisa saber como o limite é calculado.

## 2. Nomes completos

Regra 5: nada de nomes abstratos, nem em `for`.

**Modelo** (`Inventory.addItem`): `remainingQuantity`, `slot`,
`stackSize`, `newSlotsNeeded`. Todos dizem o que guardam.

**Modelo** (`Inventory.removeItem`):

```java
for (int slotIndex = slots.size() - 1; slotIndex >= 0 && remainingQuantity > 0; slotIndex--) {
    InventorySlot slot = slots.get(slotIndex);
    ...
    slots.remove(slotIndex);
```

O `slotIndex` diz que é a posição de um slot.

**Modelo** (`Entity`): o construtor e os campos usam os mesmos conceitos,
sem repetir o nome de uma classe para guardar outra coisa:

```java
public Entity(double initialLife, double baseDamage, Classes entityClass, double damageMultiplier) {
    this(initialLife, baseDamage, entityClass, damageMultiplier, null, new ChanceRoller());
}

protected Entity(double initialLife, double baseDamage, Classes entityClass, double damageMultiplier,
                 String name, ChanceRoller chanceRoller) {
    this.life = new Life(initialLife);
    this.damage = new Damage(baseDamage);
    this.damageMultiplier = new Multiplier(damageMultiplier);
    this.entityClass = entityClass;
    ...
}
```

`initialLife` é o número recebido, `life` é o objeto `Life`; o mesmo vale
para `baseDamage`/`damage`. `damageMultiplier` diz que o valor multiplica
o dano, e o getter `getMultiplier()` devolve um `Multiplier`, então o
nome combina com o que ele entrega.

## 3. Métodos pequenos: uma etapa por método

Regra 3: o método tende a 60 linhas, e o `addItem` está bem abaixo
disso. Ele valida, completa as pilhas existentes e abre slots novos,
cada etapa em um método de nome claro:

```java
public void addItem(Item item, int quantity) {
    if (!canAdd(item, quantity)) { // canAdd também valida os argumentos
        throw new InventoryFullException("O inventário está cheio! Não foi possível adicionar todos os itens.");
    }

    int remainingQuantity = fillExistingSlots(item, quantity);
    openNewSlots(item, remainingQuantity);
}

private int fillExistingSlots(Item item, int quantity) {
    int remainingQuantity = quantity;

    for (InventorySlot slot : slots) {
        if (remainingQuantity > 0 && isSameItem(slot, item)) {
            int quantityToAdd = Math.min(remainingQuantity, spaceLeft(slot));
            slot.quantity += quantityToAdd;
            remainingQuantity -= quantityToAdd;
        }
    }
    return remainingQuantity;
}

private void openNewSlots(Item item, int quantity) {
    int remainingQuantity = quantity;

    while (remainingQuantity > 0) {
        int stackQuantity = Math.min(remainingQuantity, stackLimit(item));
        slots.add(new InventorySlot(item, stackQuantity));
        remainingQuantity -= stackQuantity;
    }
}
```

**Modelo.** O `addItem` passa a descrever o que faz, e cada apoio resolve
uma etapa.

Isso só vale a pena quando o método cresce ou ganha uma regra nova. Um
método curto e claro não precisa ser dividido.

## 4. Constantes no lugar de números soltos

**Modelo** (`Entity`): a chance de multiplicar fica em uma constante com
nome:

```java
private static final int MULTIPLIER_CHANCE_PERCENT = 30;

boolean isCritical = chanceRoller.roll(MULTIPLIER_CHANCE_PERCENT);
```

**Modelo** (`RegenCooldown`): o tempo de recarga também:

```java
private static final int REGEN_COOLDOWN_TURNS = 4;

public void trigger() {
    turnsLeft = REGEN_COOLDOWN_TURNS;
}
```

**Modelo** (`HealthPotion`): o limite de pilha dispensa comentário:

```java
private static final int MAX_POTIONS_PER_SLOT = 10;

super("HEALTH_POTION",
        "Poção de Vida",
        "Recupera " + healAmount + " de vida.",
        ItemType.POTION,
        MAX_POTIONS_PER_SLOT,
        ItemProperties.STACKABLE, ItemProperties.CONSUMABLE);
```

## 5. Validar na entrada e falhar cedo

**Modelo** (`Inventory`): toda entrada inválida é recusada logo no
começo, com uma mensagem que diz o problema, em um só lugar:

```java
private void validateItem(Item item, int quantity) {
    if (item == null) {
        throw new IllegalArgumentException("O item não pode ser nulo.");
    }
    if (quantity <= 0) {
        throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
    }
}
```

O `Entity` faz o mesmo no construtor (`entityClass == null` lança
`NullPointerException`) e os atributos recusam valores fora da faixa:
`Life` aceita de 820 a 2200, `Damage` de 10 a 120 e `Multiplier` de 1 a
10. Uma entidade inválida nunca chega a existir.

**Modelo:** o `core` inteiro escreve as mensagens de erro em português.
`Item`, `Life`, `Damage`, `Multiplier`, `Entity` e `Inventory` seguem o
mesmo idioma, então a mensagem não muda de língua conforme a classe.

## 6. Retorno ou exceção?

O projeto segue uma regra clara, escrita em `Inventory.md`:

- **Situação normal do jogo** devolve um resultado. A mochila cheia é
  normal, então `Player.addItemToInventory` devolve `false` e
  `Player.dropItem` devolve um `DropResult`.
- **Erro de programação** lança exceção. Item nulo ou quantidade menor
  ou igual a zero nunca deveriam acontecer, então o `Inventory` lança
  `IllegalArgumentException`.

```java
// Player: a mochila cheia é uma situação do jogo, não um erro
public boolean addItemToInventory(Item item, int quantity) {
    if (!inventory.canAdd(item, quantity)) {
        return false;
    }
    inventory.addItem(item, quantity);
    return true;
}
```

O `Inventory` oferece `canAdd` justamente para quem prefere perguntar
antes de tentar, sem precisar capturar `InventoryFullException`.

## 7. Encapsulamento

**Modelo** (`Inventory`):

- A lista de slots é privada e sai para fora como somente leitura
  (`Collections.unmodifiableList`).
- O construtor de `InventorySlot` é privado e a quantidade só é
  alterada pelo próprio `Inventory`. Quem está fora só consulta
  (`getItem`, `getQuantity`).
- O `Player` guarda o `Inventory` como `private final` e expõe
  operações de mais alto nível.

**Modelo** (`Entity`): os campos são `private` e só mudam pelos setters,
que passam pelas validações:

```java
private String name;
private Life life;
private Damage damage;
private Classes entityClass;
private Multiplier damageMultiplier;
private Effect activeEffect;
private final RegenCooldown regenCooldown = new RegenCooldown();
private final ChanceRoller chanceRoller;
```

Qualquer subclasse consulta pelos getters (`getLife`, `getDamage`,
`getEntityClass`, `getMultiplier`) em vez de trocar o campo direto.

## 8. Uma responsabilidade por classe

**Modelo** (`HealthPotion`): ela só sabe o que fazer com quem a usa:

```java
@Override
public void use(Entity user) {
    user.regeneration(healAmount);
}
```

O item não conhece o inventário. Quem gasta a unidade é o `Player`. Mudar
as regras de inventário não mexe em nenhum item.

**Modelo** (`Entity`): o tempo de recarga e o sorteio ficam em
componentes próprios, cada um com um motivo para mudar:

```java
private final RegenCooldown regenCooldown = new RegenCooldown();
private final ChanceRoller chanceRoller;

public boolean canRegenerate() { return regenCooldown.isAvailable(); }
public void triggerRegenCooldown() { regenCooldown.trigger(); }
public void updateCooldowns() { regenCooldown.update(); }
```

O `ChanceRoller` é recebido de fora no construtor protegido, o que
permite um teste entregar um sorteio controlado em vez de depender da
aleatoriedade. A `Entity` fica com o que é dela: os atributos e o
combate.

O tamanho da classe não é o critério. O critério é quantos motivos ela
tem para mudar.

## 9. Javadoc que ajuda

O Javadoc precisa dizer o que o código faz **e continuar verdadeiro**.

**Modelo** (`Entity.attack`): o retorno descreve o `AttackResult` que o
método devolve hoje:

```java
/**
 * ...
 * @param target entidade que receberá o dano
 * @return resultado do ataque, com o dano final causado e se foi crítico
 */
@Override
public AttackResult attack(Entity target) {
```

**Modelo** (`Inventory`): a classe também tem Javadoc, escrito a partir
das regras de `Inventory.md`, e o `addItem` fica assim:

```java
/**
 * Adiciona o item ao inventário, completando as pilhas existentes do
 * mesmo item e abrindo novos slots para o que sobrar.
 *
 * <p>A adição é atômica: se a quantidade inteira não couber, nada é
 * alterado.</p>
 *
 * @param item     item a guardar (não pode ser nulo)
 * @param quantity quantidade a guardar (maior que zero)
 * @throws IllegalArgumentException se o item for nulo ou a quantidade
 *                                  não for maior que zero
 * @throws InventoryFullException   se a quantidade não couber nos slots
 */
public void addItem(Item item, int quantity)
```

E o `removeItem`:

```java
/**
 * Remove a quantidade pedida do item, consumindo primeiro os slots mais
 * recentes e apagando os que ficarem vazios.
 *
 * <p>A remoção é atômica: se o inventário não tiver a quantidade
 * inteira, nada é removido.</p>
 *
 * @param item     item a remover (não pode ser nulo)
 * @param quantity quantidade a remover (maior que zero)
 * @throws IllegalArgumentException se o item for nulo ou a quantidade
 *                                  não for maior que zero
 * @throws IllegalStateException    se o inventário tiver menos do que a
 *                                  quantidade pedida
 */
public void removeItem(Item item, int quantity)
```

## 10. Comentários explicam o porquê

Um comentário não repete o código: ele explica por que o código é assim.

**Modelo** (`Entity`):

```java
private final RegenCooldown regenCooldown = new RegenCooldown(); // Inicia disponível para a habilidade poder ser usada no início do combate
```

**Modelo** (`Inventory`):

```java
if (!canAdd(item, quantity)) { // canAdd também valida os argumentos
```

Nos dois casos, o código mostra **o quê**, e o comentário diz o motivo
que não está visível nele.

## 11. Ordem dentro da classe

Para o arquivo ser fácil de percorrer: constantes, campos, construtores,
métodos públicos e, no final, os métodos privados de apoio.

**Modelo** (`Inventory`): os públicos `addItem`, `canAdd`, `removeItem`,
`countOf`, `contains` e `getSlots` ficam juntos no começo, e os privados
`validateItem`, `fillExistingSlots`, `openNewSlots`, `isStackable`,
`stackLimit`, `spaceLeft` e `isSameItem` ficam no final. Assim, a parte
pública, que é o que quem usa a classe precisa ler, está toda antes dos
detalhes de apoio.

## 12. Camadas do projeto

O `core` nunca importa nada de fora dele. Os dois arquivos seguem isso:
o `Inventory` só importa `java.util` e a própria exceção, e o `Entity` só
importa pacotes do `core`. Eles não sabem que existe terminal, tela ou
teclado.

Quando o `core` precisa mostrar algo, ele chama uma interface
(`CombatPresenter`, `InventoryPresenter`) e a `view` implementa. Por isso
o `Inventory` não imprime nada: quem mostra a mochila é o
`InventoryPresenter`.

## Checklist de escrita

- [ ] Cada método diz o que faz pelo nome, sem precisar de comentário.
- [ ] Nenhum nome abstrato, nem em `for`.
- [ ] Números com significado viraram constantes nomeadas.
- [ ] Entradas inválidas são recusadas no começo, com mensagem clara.
- [ ] Situação normal do jogo devolve resultado, erro de programação
      lança exceção.
- [ ] Campos privados e listas expostas somente para leitura.
- [ ] A classe tem um só motivo para mudar.
- [ ] O Javadoc descreve o que o código faz hoje.
- [ ] Comentários explicam o porquê, não o quê.
- [ ] Métodos públicos primeiro, privados no final.
- [ ] O `core` continua sem importar nada de fora dele.

# Guia de uso de IA no projeto

Este documento define **como a IA deve trabalhar neste projeto**.
Ele vale para qualquer assistente de IA que leia, crie ou
modifique código aqui, e também serve de checklist para quem
revisa o resultado.

## Contexto rápido do projeto

- Jogo de RPG de terminal em **Java 25** com **Maven**.
- O código fica em `../../src/main/java/dete/org`, dividido em camadas:
  `core` (regras do jogo), `view/terminal` (interface com o
  jogador) e `init` (montagem do jogo).
- O `core` **nunca** importa nada de fora dele. Ele define
  interfaces (`CombatPresenter`, `MenuPresenter`,
  `InventoryPresenter` e `PlayerInput`) e a `view` as implementa.
  - Antes de mexer no código, leia
    [Arquitetura](Arquitecture.md),
    [Camada de apresentação](../view/Presentation.md),
    [Escrita de Código](CodeWriting.md) e
    [Testes](Testing.md).

## Regras

### 1. Dividir responsabilidades (SOLID)

Cada classe resolve **uma coisa só**. Se for preciso usar "e" para
descrever o que a classe faz, ela deve ser dividida.

| Princípio | Como aplicar aqui |
|-----------|-------------------|
| **S**: responsabilidade única | Uma classe, um motivo para mudar. Ex.: carregar áudio, tocar áudio e listar os sons são três responsabilidades. |
| **O**: aberto/fechado | Novos comportamentos entram com novas classes, sem reescrever as antigas. Ex.: um novo item é uma nova subclasse de `Item`. |
| **L**: substituição de Liskov | Uma subclasse ou implementação funciona no lugar da sua base sem surpresas. |
| **I**: segregação de interfaces | Interfaces pequenas e focadas. Uma interface que mistura assuntos deve ser separada. |
| **D**: inversão de dependência | O `core` depende de interfaces que ele mesmo define, nunca de implementações da `view`. |

Prefira várias classes pequenas e simples a uma classe grande
e esperta.

### 2. Limite de tamanho de classe

- Uma classe tem **no máximo entre 250 a 350 linhas**. O Javadoc **não conta**
  nessa contagem: ele é descontado.
- Se o arquivo passar disso, a solução é **dividir por
  responsabilidade**, não comprimir o código.

### 3. Tamanho de método

- Um método **tende a não passar de 60 linhas**, sem contar o
  Javadoc. O ideal é bem menos.
- Quando passar de 60, o método precisa estar **bem distribuído**:
    - blocos separados por linhas em branco, cada um com uma
      etapa clara;
    - variáveis legíveis, que explicam o que guardam;
    - trechos extraídos para métodos legíveis quando isso deixar o
      código mais claro;
    - nomes completos e claros em tudo, como na regra 5.
- Em geral, um método longo deve ser quebrado em métodos
  privados com nomes que expliquem cada etapa.

### 4. Arquivos sempre enxutos

- Depois de escrever ou alterar uma classe, **releia e enxugue**:
  remova código morto, imports sem uso, comentários que só repetem
  o código e duplicações.
- O arquivo deve ser fácil de ler de cima a baixo.

### 5. Nomes claros e completos

Vale para classes, métodos e principalmente **variáveis**. Nomes
abstratos ou abreviados **não são permitidos**, inclusive em
`for` e em lambdas.

| Evite | Use |
|-------|-----|
| `i` (em um `for` sobre slots) | `slotIndex` |
| `r` (em um `for` sobre linhas) | `rowIndex` |
| `n` | `truncatedNotice` |
| `b` | `readByte` |
| `v` | `lifeValue` |
| `ms` | `pauseMilliseconds` |
| `d` | `digitValue` |
| `Rgb(int r, int g, int b)` | `Rgb(int red, int green, int blue)` |

Um bom nome diz **o que a coisa é ou faz**, sem precisar de
comentário. Métodos começam com verbo (`renderHistoryRows`,
`readInteractiveChoice`).

Para mais informações consulte [Escrita de Código](CodeWriting.md).

### 6. Documentar toda modificação

Sempre que a IA criar ou alterar algo, ela entrega junto:

1. **Javadoc** em todas as classes, interfaces e métodos
   envolvidos, explicando o que fazem (e o `@param` e o
   `@return` quando houver).
2. **Um arquivo `.md`** na pasta `Document` explicando a
   mudança.
    - Se a mudança envolver **mais de uma responsabilidade ou
      feature**, crie **um arquivo por responsabilidade ou
      feature**.
    - Se já existir um `.md` para aquela feature, atualize-o em vez
      de criar outro.
    - Se caso tiver features que estão conectadas, mas são separadas
    você pode conectar eles no texto, avisando para ler também o documento.
    - Inclua o novo arquivo (e apenas um) na seção *Documentação* do `../../README.md`
    caso se for mudança arquitetural do projeto.

### 7. Revisão de arquitetura

Em toda modificação, a IA revisa se o resultado respeita a
arquitetura do projeto:

- O `core` não importa nada de `view`, `init` ou de qualquer
  pacote de fora dele?
- O `core` fala com o mundo externo (terminal, áudio, tela)
  **só por interfaces** definidas nele?
- A `view` e o `init` apenas usam o `core`?
- Cada classe nova está no pacote que combina com sua função?
- A [Arquitetura](Arquitecture.md) continua verdadeira? Se não,
  ela deve ser atualizada.

### 8. Pastas por comportamento ou feature

- Cada **comportamento** do jogo tem a sua própria pasta (pacote). As
  classes que participam daquele comportamento ficam juntas nela.
- Cada **feature** também ganha uma pasta própria: tudo o que existe
  só para aquela feature (classes, DTOs, exceções) fica dentro dela.
- O critério de agrupamento é o **comportamento ou a feature**, não o
  tipo de classe. Não junte todos os DTOs, exceções ou utilitários em
  uma pasta só porque são do mesmo tipo.
- Uma pasta não mistura comportamentos diferentes. Se ela começar a
  acumular assuntos distintos, divida em subpastas por comportamento
  ou feature.
- O nome da pasta é claro e sem abreviação, e diz qual comportamento
  ou feature ela agrupa.
- As dependências entre pastas continuam respeitando a regra 7: o
  `core` não importa `view`, `init` nem nada de fora dele.

### Sobre o escopo da revisão

Revisar **não é** alterar por conta própria. Se, durante a revisão,
a IA encontrar problemas fora do que foi pedido (uma classe
acima do limite, um nome abstrato em outro arquivo), ela **informa
o achado** e só corrige se isso for pedido.

## Fluxo de trabalho da IA

1. **Entender:** ler os documentos da pasta `..` ligados ao
   assunto e o código que será tocado.
2. **Planejar:** decidir como dividir as responsabilidades antes
   de escrever, respeitando o limite de 250 linhas por classe e
   a meta de 60 linhas por método.
3. **Implementar:** escrever com nomes completos e Javadoc.
4. **Enxugar:** reler cada arquivo alterado e remover o excesso.
5. **Compilar:** rodar `bash scripts/bash/build.sh`
   (veja o [Guia de comandos](../COMMANDS.md)).
6. **Documentar:** criar ou atualizar os `.md` necessários.
7. **Revisar a arquitetura:** passar pela lista das regras 7 e 8.
8. **Relatar:** dizer o que foi feito e quais achados ficaram de
   fora.

## Checklist antes de entregar

- [ ] Cada classe tem uma responsabilidade só.
- [ ] Nenhuma classe passa de 250 a 350 linhas.
- [ ] Métodos tendem a ficar em até 60 linhas; os que passam
  estão bem distribuídos e legíveis.
- [ ] Nenhum nome abstrato ou abreviado, nem em `for`.
- [ ] Javadoc em todas as classes e métodos alterados.
- [ ] `.md` criado ou atualizado, um por responsabilidade ou
  feature.
- [ ] Cada comportamento ou feature tem a sua própria pasta, com as
  classes que pertencem a ela.
- [ ] O projeto compila.
- [ ] A arquitetura foi revisada e continua respeitada.
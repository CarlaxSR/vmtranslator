# VMTranslator (VM → Assembly Hack)

Tradutor completo da linguagem VM para Assembly Hack (Projects 07 e 08 do Nand2Tetris).

## Integrantes da Dupla
- Carla Sofia Santos Ribeiro - Matrícula: 20260001259
- Marcos Davi Taveira de Sousa - Matrícula: 20260001197

## Vídeo de Demonstração
- [Assistir à Demonstração Completa]((https://drive.google.com/file/d/1ZczFBVf8vVN1RqFqOdWegQlLBrQ7d2wC/view?usp=sharing))

## Linguagem e Versão
- **Java (JDK 17+)** — escolhida pela continuidade do ecossistema usado no JackCompiler e pela tipagem estática (`enum` e `record`) na modelagem dos comandos VM.
- **Dependências:** apenas a biblioteca padrão do Java (sem dependências externas).

## Estrutura do Projeto
```text
vmtranslator/
├── src/
│   ├── parser/
│   │   ├── CommandType.java   # Enum com os tipos de comando VM
│   │   ├── Command.java       # Record imutável com o comando decomposto
│   │   └── Parser.java        # Leitura, remoção de comentários e tokenização
│   ├── codewriter/
│   │   └── CodeWriter.java    # Tradução dos comandos VM para Assembly Hack
│   └── main/
│       └── Main.java          # Driver para arquivo único (.vm) ou diretório
└── Readme.md
```

## Funcionalidades Implementadas
- **Parte 1 (Project 07):**
  - Comandos aritméticos e lógicos (`add`, `sub`, `neg`, `eq`, `gt`, `lt`, `and`, `or`, `not`).
  - Acesso à memória (`push` e `pop`) nos segmentos `constant`, `local`, `argument`, `this`, `that`, `temp`, `pointer` e `static`.
- **Parte 2 (Project 08):**
  - Controle de fluxo (`label`, `goto`, `if-goto`) com escopo por função (`funcao$rotulo`).
  - Chamada e retorno de funções (`function`, `call`, `return`) com rótulos de retorno únicos (`chamador$ret.i`).
  - Código de bootstrap (`SP = 256` e `call Sys.init 0`) gerado automaticamente ao traduzir diretórios que contêm `Sys.vm`.

## Como Compilar
Na raiz do projeto (`vmtranslator/`):
```bash
javac -d out src/parser/*.java src/codewriter/*.java src/main/*.java
```

## Como Executar

### 1. Traduzir um arquivo `.vm` individual (sem bootstrap)
Gera o arquivo `.asm` na mesma pasta do `.vm` de entrada:
```bash
java -cp out main.Main Test/SimpleAdd/SimpleAdd.vm
```

### 2. Traduzir um diretório completo (gera `<Diretorio>/<Diretorio>.asm`)
Traduz todos os `.vm` da pasta em sequência, adicionando o bootstrap quando houver `Sys.vm`:
```bash
java -cp out main.Main Test/FibonacciElement
```

## Validação (CPU Emulator)

| Parte | Teste | Tipo de entrada | Bootstrap | Resultado |
|---|---|---|---|---|
| 1 | `SimpleAdd` | Arquivo | Não | Passou |
| 1 | `StackTest` | Arquivo | Não | Passou |
| 1 | `BasicTest` | Arquivo | Não | Passou |
| 1 | `PointerTest` | Arquivo | Não | Passou |
| 1 | `StaticTest` | Arquivo | Não | Passou |
| 2 | `BasicLoop` | Arquivo | Não | Passou |
| 2 | `FibonacciSeries` | Arquivo | Não | Passou |
| 2 | `SimpleFunction` | Arquivo | Não | Passou |
| 2 | `NestedCall` | Diretório | Sim | Passou |
| 2 | `FibonacciElement` | Diretório | Sim | Passou |
| 2 | `StaticsTest` | Diretório | Sim | Passou |

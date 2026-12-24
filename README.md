# Modern Waypoints

*English: client-side waypoints for Minecraft 1.8.9, with customizable plates and sharing through chat. See [modrinth/description.md](modrinth/description.md).*

Mod client-side para criar, ver e compartilhar waypoints. Cada waypoint aparece no mundo como uma
"placa" flutuante com a cabeça de quem criou, o nome e a distância.

![Placa de um waypoint no mundo](docs/images/plate.webp)

## Baixar e instalar

1. Baixe o jar em [Releases](https://github.com/swag10bala/modern-waypoints/releases/latest).
2. Coloque na pasta `mods` do Minecraft 1.8.9 com Fabric/Ornithe (por exemplo, o OneClient).

O jar para Fabric **não abre no Forge**. Para usar no Forge, compile o projeto (veja [Compilar](#compilar)).

| Criar waypoint | Configurações |
|---|---|
| ![Tela de criar waypoint](docs/images/create.png) | ![Tela de configurações](docs/images/settings.webp) |

## Como usar

| Tecla | Ação |
|-------|------|
| **N** | Criar waypoint na sua posição |
| **M** | Abrir a lista de waypoints e as configurações |

As teclas podem ser trocadas em *Opções > Controles > Modern Waypoints*.

- **Lista**: mostrar/ocultar, editar, copiar o código de compartilhamento e apagar (clique duas vezes em *Apagar*). Use a roda do mouse para rolar.
- **Editor**: `Tab` pula entre os campos, `Enter` salva, `Esc` volta. O botão *Aqui* preenche com a sua posição.
- **Compartilhar**: *Copiar* põe um código na área de transferência; cole no chat. Quem tiver o mod no mesmo servidor recebe uma mensagem clicável para adicionar.
- Os waypoints são separados por servidor/mundo.

### Configurações (aba *Configurações*)

| Placa do waypoint | Menus |
|---|---|
| Tamanho, espaçamento, opacidade do fundo | Opacidade do fundo |
| **Arredondamento** (0 = cantos retos) | **Arredondamento dos painéis** |
| Destaque da cor: linha embaixo, borda ou nenhum | **Arredondamento dos botões** |
| Mostrar cabeça do dono | |
| **Transparência de perto**: a que distância começa (0 = desligado) e a opacidade mínima | |

Tudo é salvo sozinho em `.minecraft/config/waypoints/settings.json`. O botão *Restaurar padrão* volta tudo ao original.

## Compilar

Precisa de um **JDK 17 ou 21** para rodar o Gradle (o Java 8 usado para compilar o mod é baixado automaticamente).
Java 22 ou mais novo não funciona com o Gradle 8.8. Se o seu `java` padrão for mais novo, aponte `JAVA_HOME` para um JDK 21 antes de compilar.
Não atualize o Gradle além da 8.8: com versões mais novas, o Loom 0.10 gera um jar vazio.

```powershell
./gradlew build
```

O jar fica em `build/libs/ModernWaypoints.jar`. Para abrir o Minecraft com o mod: `./gradlew runClient`.

### Versão Fabric/Ornithe

O código fica em `fabric/`. Os arquivos em comum são cópias dos de `src/`, então mudanças precisam ser feitas nos dois lugares.
No lugar dos eventos do Forge, ela usa os mixins de `com.waypoints.mixin`. Para compilar, use `fabric/build.ps1`; o começo
do script lista as ferramentas necessárias, que não estão no repositório.

## Onde mexer

```
src/main/java/com/waypoints/
├── WaypointsMod.java        ponto de entrada: liga tudo
├── config/
│   ├── ModConfig.java       campos das configurações e valores padrão
│   └── ConfigOptions.java   lista das opções da aba Configurações (limites dos sliders)
├── gui/
│   ├── Theme.java           TODAS as cores
│   ├── BaseScreen.java      base das telas (canvas fixo 960x540, cliques, teclado, rolagem)
│   ├── screen/              as telas: lista, editor, confirmação de compartilhamento
│   └── widget/              botão, checkbox, slider, campo de texto, amostra de cor
├── render/
│   ├── WaypointRenderer.java desenho das placas no mundo
│   └── RoundedRect.java      retângulos com cantos arredondados (menus e mundo)
├── share/                   código de compartilhamento pelo chat
├── waypoint/                Waypoint, armazenamento, dimensões, paleta de cores
├── input/KeyBindings.java   teclas padrão
└── util/                    JSON, chat e log
src/main/resources/assets/waypoints/lang/   textos (en_US e pt_BR)
```

Receitas rápidas:

- **Nova configuração**: adicione o campo em `ModConfig`, uma linha em `ConfigOptions` e o nome nos arquivos `lang`. A aba Configurações cria o controle sozinha.
- **Mudar cores**: `gui/Theme.java`. **Mudar a paleta do editor**: `waypoint/WaypointColors.java`.
- **Mudar textos ou traduzir**: `assets/waypoints/lang/*.lang`.
- **Mudar versão**: `gradle.properties` e `WaypointsMod.VERSION`.

Os arquivos salvos (`config/waypoints/*.json`) continuam compatíveis com a versão 1.0.x.

## Licença

[MIT](LICENSE). O histórico de versões está em [CHANGELOG.md](CHANGELOG.md).

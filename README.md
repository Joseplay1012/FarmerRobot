[Read in English](#farmerrobot-en) | [Ler em Português](#farmerrobot-pt)

---

# FarmerRobot (PT)

Um sistema de bots fazendeiros de alta performance para Spigot/Bukkit (Minecraft 1.21+).

## Visão Geral
Este plugin gerencia múltiplos bots fazendeiros ativos simultaneamente no mundo de forma previsível e consistente. O sistema foi totalmente arquitetado para mitigar gargalos comuns de agendamento e varreduras 3D no Minecraft, garantindo que o servidor permaneça estável mesmo com centenas de bots ativos.

## Principais Recursos e Soluções implementadas

*   **Agendador Baseado Estritamente em Ticks Globais**:
    *   Substituição do controle baseado em tempo real (`System.currentTimeMillis()` e `nanoTime()`) por ticks reais do Minecraft.
    *   Garantia de execução de no máximo uma execução por bot por tick global.
    *   Estrutura Copy-on-Write thread-safe para gerenciamento da lista de bots ativos, eliminando alocação excessiva de lixo no loop quente e prevenindo `ConcurrentModificationException`.

*   **Distribuição de Cargas Estática (Round-Robin)**:
    *   Ao spawnar um bot, um offset de cooldown inicial é calculado de forma determinística (`registrationCounter++ % interval`), distribuindo a carga de execução uniformemente entre os ticks do servidor e eliminando picos de processamento (lag spikes).

*   **Cache Dinâmico de Plantações**:
    *   Chega de loops lentos ou varreduras volumétricas por tick. O bot realiza apenas um escaneamento local rápido ao ser gerado e armazena os alvos válidos em um `LinkedHashSet`.
    *   No tick de execução, o bot age diretamente sobre a primeira coordenada e rotaciona o elemento para o fim da fila ($O(1)$ de verificação e execução).

*   **Invalidação Reativa e Desacoplada (Event-Driven)**:
    *   O cache de plantações é mantido 100% atualizado ouvindo a eventos do servidor (`BlockBreakEvent`, `BlockPlaceEvent`, `BlockGrowEvent`, `PlayerInteractEvent` como capina/farinha de osso, etc.).
    *   Isso garante consistência instantânea caso jogadores alterem o mundo dinamicamente.

*   **Segurança de Chunks**:
    *   Os bots evitam operações e verificações caso seu chunk de origem seja descarregado (`isChunkLoaded()`), evitando o carregamento forçado de chunks e vazamentos de memória.

---

## Vídeo de Demonstração

Confira o vídeo de demonstração mostrando a inteligência e o comportamento de plantação/crescimento dos bots em ação, bem como sua distribuição uniforme sob carga:

[![Demonstração do FarmerRobot](https://i.imgur.com/08zqhkG.png)](https://youtu.be/xvmbYGHuz9A)
*(Clique na imagem acima ou no link abaixo para assistir)*

[Assistir ao Vídeo de Demonstração no YouTube](https://youtu.be/xvmbYGHuz9A)

---

## Compilação e Instalação

Para compilar o projeto, utilize o Maven:

```bash
mvn clean package
```

Após a compilação, o JAR gerado na pasta `target` deve ser colocado na pasta `plugins/AllianceUtils/extensions/` do seu servidor Spigot/Paper. Além disso, certifique-se de instalar a dependência `AllianceUtils` baixando-a em [https://github.com/joseplay1012/allianceutils](https://github.com/joseplay1012/allianceutils).


> [!NOTE]
> Este sistema **não é persistente**. Ou seja, ao reiniciar os robôs, todos eles serão perdidos.
> Caso necessário, você pode modificar a implementação para adicionar persistência.
---

# FarmerRobot (EN)

A high-performance farmer bot system for Spigot/Bukkit (Minecraft 1.21+).

## Overview
This plugin manages multiple farmer bots active simultaneously in the world in a predictable and consistent manner. The system was completely architected to mitigate common scheduling and 3D scanning bottlenecks in Minecraft, ensuring server stability even with hundreds of active bots.

## Key Features & Implemented Solutions

*   **Strictly Global Tick-Based Scheduler**:
    *   Replaced real-time controls (`System.currentTimeMillis()` and `nanoTime()`) with actual Minecraft ticks.
    *   Guarantees a maximum of one execution per bot per global tick.
    *   Thread-safe Copy-on-Write structure for managing the active bots list, eliminating garbage allocation in the hot loop and preventing `ConcurrentModificationException`.

*   **Deterministic Load Distribution (Round-Robin)**:
    *   When spawning a bot, an initial cooldown offset is calculated deterministically (`registrationCounter++ % interval`), distributing the execution load uniformly across server ticks and eliminating performance spikes (lag spikes).

*   **Dynamic Crop Cache**:
    *   No more slow loops or volumetric 3D sweeps per tick. The bot performs a single fast local scan when spawned and stores valid targets in a `LinkedHashSet`.
    *   On the execution tick, the bot acts directly on the first coordinate and rotates the element to the end of the queue ($O(1)$ verification and execution).

*   **Reactive and Decoupled Invalidation (Event-Driven)**:
    *   The crop cache is kept 100% updated by listening to server block events (`BlockBreakEvent`, `BlockPlaceEvent`, `BlockGrowEvent`, `PlayerInteractEvent` such as hoeing/bone meal, etc.).
    *   This ensures instant consistency if players modify the world dynamically.

*   **Chunk Safety**:
    *   Bots skip operations and checks if their containing chunk is unloaded (`isChunkLoaded()`), preventing forced chunk loading and memory leaks.

---

## Demonstration Video

Check out the demonstration video showing the bots' intelligence, planting/growth behavior, and uniform distribution under load:

[![FarmerRobot Demonstration](https://i.imgur.com/08zqhkG.png)](https://youtu.be/xvmbYGHuz9A)
*(Click the image above or the link below to watch)*

[Watch the Demonstration Video on YouTube](https://youtu.be/xvmbYGHuz9A)

---

## Compilation & Installation

To compile the project, use Maven:

```bash
mvn clean package
```



After compilation, place the generated JAR file from the `target` directory into the `plugins/AllianceUtils/extensions/` folder of your Spigot/Paper server. Additionally, make sure to install the `AllianceUtils` dependency by downloading it from [https://github.com/joseplay1012/allianceutils](https://github.com/joseplay1012/allianceutils).

> [!NOTE]
> This system is **not persistent**. In other words, restarting the robots will result in them all being lost.
> If necessary, you can modify the implementation to add persistence.
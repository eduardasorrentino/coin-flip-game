# Coin Flip Game

Jogo desktop em Java que simula o lançamento de uma moeda (cara ou coroa), desenvolvido para demonstrar a aplicação prática de padrões de projeto GoF.

## Funcionalidades

- Interface gráfica interativa.
- Simulação aleatória do lançamento da moeda.
- Animação da moeda girando antes de revelar o resultado.
- Escolha entre cara ou coroa.
- Contagem de pontuação.
- Cinco tentativas por partida.
- Botões travados enquanto a moeda gira, indicando quando a jogada acontece.
- Opção de reiniciar a partida.
- Visual minimalista em azul-escuro e dourado, com cantos arredondados.

## Padrões de Projeto

### Singleton — Padrão Criacional

Implementado em `GameManager.java` para garantir uma única instância responsável por gerenciar o estado do jogo: pontuação, tentativas e fim de partida.

### Facade — Padrão Estrutural

Implementado em `GameFacade.java` para oferecer uma interface simplificada entre a interface gráfica e a lógica do jogo. A tela conversa apenas com a Facade, sem conhecer `Coin` ou `GameManager`.

## Tecnologias

- Java 17
- Java Swing
- IntelliJ IDEA
- Git e GitHub

## Estrutura do Projeto

| Classe | Responsabilidade |
|---|---|
| Main | Ponto de entrada da aplicação |
| Coin | Sorteio aleatório da moeda |
| GameManager | Gerenciamento do estado do jogo |
| GameFacade | Acesso simplificado às operações do jogo |
| GameWindow | Interface gráfica e animação da moeda |

## Fluxo de uma Jogada

1. O jogador clica em **CARA** ou **COROA** na `GameWindow`.
2. A `GameWindow` chama `GameFacade.play(escolha)`.
3. A Facade verifica no `GameManager` se a partida já terminou.
4. A `Coin` sorteia o resultado.
5. O `GameManager` registra a tentativa e, se houve acerto, soma um ponto.
6. O resultado volta para a tela, que anima a moeda girando com os botões travados.
7. Ao fim da animação, a moeda mostra a face sorteada e o placar é atualizado.

## Como Executar

### Pelo IntelliJ IDEA

1. Clone este repositório.
2. Abra o projeto no IntelliJ IDEA.
3. Configure o JDK 17 ou superior.
4. Marque a pasta `src` como *Sources Root*, se necessário.
5. Execute a classe `Main.java`.

### Pelo terminal

Na pasta `coin-flip-game`:

```
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

## Finalidade Acadêmica

Este projeto foi desenvolvido para a disciplina de Padrões de Projeto, com foco em arquitetura de software, separação de responsabilidades e padrões de projeto GoF.

## Autoria

Eduarda Sorrentino — estudante de Sistemas para Internet.

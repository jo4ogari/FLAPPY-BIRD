# 🐦 Flappy Bird em Java

Recriação do clássico Flappy Bird feita em **Java puro com Swing**, sem nenhuma engine de jogos.

## 🎮 Como jogar

- **Espaço** → o pássaro pula
- Passe entre os canos sem encostar neles nem cair no chão
- Cada par de canos que você passa vale **1 ponto**
- Deu Game Over? Aperte **Espaço** para jogar de novo

## ⚙️ Como funciona por dentro

| Parte | O que faz |
|---|---|
| **Game loop** | Um `Timer` roda o jogo a 60 quadros por segundo: mexe tudo e redesenha a tela |
| **Gravidade** | A cada quadro a velocidade de queda aumenta, então o pássaro cai cada vez mais rápido |
| **Canos** | A cada 1,5 segundo nasce um par de canos numa altura sorteada |
| **Colisão** | Compara o retângulo do pássaro com o de cada cano para ver se eles se sobrepõem |
| **Pontuação** | Cada cano vale 0,5 ponto, então um par (cima + baixo) soma 1 |

> 💡 **Curiosidade:** no Java o eixo Y cresce para **baixo**, ou seja, o ponto (0,0) fica no canto superior esquerdo. Por isso o pulo usa um número negativo.

## ▶️ Como rodar

Você precisa do **Java (JDK)** instalado.

```bash
cd src
javac App.java FlappyBird.java
java App
```

Ou abra a pasta no **VS Code** com o *Extension Pack for Java* e clique em **Run** no arquivo `App.java`.

## 📁 Estrutura

```
src/
├── App.java          # cria a janela e inicia o jogo
├── FlappyBird.java   # toda a lógica: pássaro, canos, colisão, pontuação
└── *.png             # imagens do pássaro, dos canos e do fundo
```

## 🛠️ Tecnologias

- Java
- Swing (`JFrame`, `JPanel`, `Timer`)
- AWT (desenho e eventos de teclado)

---

Feito por **João Gari** · [@jo4ogari](https://www.instagram.com/jo4ogari/)

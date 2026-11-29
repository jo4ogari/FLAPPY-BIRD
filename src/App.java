import javax.swing.*;   // traz o JFrame (a janela)

// App é a classe que INICIA o programa
public class App {
    // main: é sempre o primeiro método que o Java roda
    public static void main(String[] args) throws Exception {

        // tamanho da janela. MEXER: tem que ser igual ao larguraborda/alturaborda do FlappyBird.java
        int larguraborda = 360;
        int alturaborda = 640;
      
           JFrame janela = new JFrame("flappy bird");   // cria a janela, chama ela de "janela" e põe "flappy bird" no título
        janela.setSize(larguraborda, alturaborda);   // define o tamanho da janela usando as duas variáveis lá de cima
        janela.setLocationRelativeTo(null);          // centraliza a janela no meio da tela (null = relativo ao monitor)
        janela.setResizable(false);                  // impede o usuário de esticar ou diminuir a janela
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // ao clicar no X, fecha o programa de verdade


  FlappyBird flappybird = new FlappyBird();  // cria o jogo (roda o construtor do FlappyBird)
   janela.add(flappybird);                    // coloca o jogo dentro da janela
   janela.pack();                             // ajusta a janela ao tamanho do jogo (setPreferredSize)
   flappybird.requestFocus(); // da foco ao jogo para a tecla espaco funcionar
    janela.setVisible(true);    // mostra a janela na tela (sempre por último, depois de configurar tudo)

    }


}

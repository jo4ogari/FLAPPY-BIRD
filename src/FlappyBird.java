// =====================================================================
//  IMPORTS: trazem ferramentas prontas do Java para usar no código
// =====================================================================
import java.awt.*;           // desenho: Image, Graphics, Color, Font, Dimension
import java.awt.event.*;     // eventos: ActionListener (timer) e KeyListener (teclado)
import java.util.ArrayList;  // lista que cresce sozinha (vamos guardar os tubos nela)
import java.util.Random; /*colocar os tubos no mapa  */
import javax.swing.*; /*É da biblioteca do jpanel  */  // JPanel, Timer, ImageIcon

// "extends JPanel"  -> FlappyBird É um painel onde dá para desenhar
// "implements ActionListener" -> promete ter o método actionPerformed (usado pelo Timer)
// "implements KeyListener"    -> promete ter keyPressed, keyTyped e keyReleased (teclado)
public class FlappyBird extends JPanel implements ActionListener, KeyListener { /* a classe flappybird está herdadndo o  JPanel - todads as funcionalidades vai poder usar na classe  */

    // tamanho da tela do jogo em pixels
    // MEXER: se mudar aqui, mude também no App.java para a janela ficar do mesmo tamanho
    int larguraborda = 360;
    int alturaborda = 640;


//image
// variáveis que vão guardar as imagens (são carregadas no construtor, lá embaixo)

Image birdImage;        // imagem do pássaro
Image backgroundImage;  // imagem do fundo
Image bottompiPeImage;  // imagem do tubo de baixo
Image topPipeImage;     // imagem do tubo de cima



// =====================================================================
//  PÁSSARO: valores iniciais (o "molde"). Eles NÃO mudam durante o jogo.
// =====================================================================
int birdX = larguraborda / 8;  // posição X inicial: 360/8 = 45 pixels da esquerda
int birdY = alturaborda / 2;   // posição Y inicial: 640/2 = 320 = meio da tela
int birdWidth = 34; //largura do passaro
int birdHeight = 24; //altura do passaro
// MEXER: aumentar birdWidth/birdHeight deixa o pássaro maior (e mais fácil de bater)

// a classe Bird é o "molde" do pássaro: junta posição, tamanho e imagem num objeto só
class Bird {
    int x = birdX;          // posição X atual (começa no valor inicial)
    int y = birdY;          // posição Y atual -> ESTA muda quando o pássaro cai/pula
    int width = birdWidth;
    int height = birdHeight;
    Image img;


    // construtor: roda quando você faz "new Bird(imagem)"
    Bird (Image img){

        this.img = img;     // "this.img" é a variável da classe; "img" é o que chegou
    }

}

// =====================================================================
//  TUBOS: valores iniciais de cada tubo
// =====================================================================
int pipeX = larguraborda; //o tubo nasce na direita, fora da tela (x = 360)
int pipeY = 0;            // Y inicial (depois é sorteado no placePipes)
int pipeWidth = 75; //largura do tubo
int pipeHeight = 512; //altura do tubo

// a classe Pipe é o "molde" de um tubo
class Pipe {
    int x = pipeX;
    int y = pipeY;
    int width = pipeWidth;
    int height = pipeHeight;
    Image img;              // imagem do tubo (de cima ou de baixo)
    boolean passed = false; //se o passaro ja passou pelo tubo (para contar ponto só 1 vez)

    // construtor: roda quando você faz "new Pipe(imagem)"
    Pipe (Image img){

        this.img = img;
    }
}

// =====================================================================
//  LÓGICA DO JOGO: variáveis que mudam enquanto você joga
// =====================================================================
//logica do jogo
    Bird bird;               // o pássaro de verdade (criado no construtor)

    // ATENÇÃO: no Java o Y cresce para BAIXO. (0,0) é o canto de cima à esquerda.
    int velocityX = -4; //velocidade dos tubos indo para a esquerda
                        // MEXER: -8 = tubos mais rápidos (mais difícil); -2 = mais lentos
    int velocityY = -9;  //velocidade do passaro subindo/descendo
                        // positivo = descendo, negativo = subindo
    int gravity = 1;    //gravidade puxando o passaro para baixo
                        // MEXER: 2 = cai muito rápido; 0 = sem gravidade (pássaro flutua)
    int forcapulo = -12;

    ArrayList<Pipe> pipes;            // lista com todos os tubos que estão no jogo
    Random random = new Random();     // gerador de números sorteados (sobrou do vídeo; o sorteio usa Math.random)

    Timer gameLoop; //atualiza o jogo 60 vezes por segundo
    Timer placePipesTimer; //cria tubos novos a cada 1,5 segundos

    boolean gameOver = false;  // vira true quando bate ou cai
    double score = 0;          // pontuação (double porque soma 0.5 por tubo)


    // =================================================================
    //  CONSTRUTOR: roda UMA vez, quando o App.java faz "new FlappyBird()"
    // =================================================================
    FlappyBird(){

        setPreferredSize(new Dimension(larguraborda, alturaborda)); // tamanho do painel
        setFocusable(true); //o painel precisa de foco para receber as teclas
        addKeyListener(this); // "this" = esta classe vai ouvir o teclado (keyPressed lá embaixo)

        // carrega as imagens. A "/" no começo quer dizer: procure na pasta src (ou bin)
        // MEXER: se o nome do arquivo estiver errado, dá NullPointerException ao rodar
        backgroundImage = new ImageIcon(getClass().getResource("/flappybirdbg.png")).getImage();
         birdImage = new ImageIcon(getClass().getResource("/flappybird.png")).getImage();
          topPipeImage = new ImageIcon(getClass().getResource("/toppipe.png")).getImage();
           bottompiPeImage = new ImageIcon(getClass().getResource("/bottompipe.png")).getImage();

bird = new Bird(birdImage);      // cria o pássaro com a imagem dele
pipes = new ArrayList<Pipe>();   // cria a lista de tubos (começa vazia)

//timer que coloca os tubos
// new Timer(TEMPO_EM_MILISSEGUNDOS, O_QUE_FAZER)  -> 1500 ms = 1,5 segundo
// MEXER: 2000 = tubos mais espaçados (mais fácil); 1000 = mais juntos (mais difícil)
placePipesTimer = new Timer(1500, new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        placePipes();   // a cada 1,5 s cria um par de tubos
    }
});
placePipesTimer.start(); // liga o timer

//game loop: 1000/60 = 16 milissegundos = 60 quadros por segundo
// "this" = quando o tempo passar, chama o actionPerformed DESTA classe
gameLoop = new Timer(1000/60, this);
gameLoop.start();
    }

    // =================================================================
    //  placePipes: cria UM PAR de tubos (cima + baixo) numa altura sorteada
    // =================================================================
    public void placePipes(){

        //sorteia a altura do tubo de cima (de -128 ate -384)
        // Math.random() sorteia entre 0 e 1. Conta: 0 - 128 - (0 até 256)
        // Y negativo = parte do tubo fica escondida acima da tela
        int randomPipeY = (int) (pipeY - pipeHeight/4 - Math.random()*(pipeHeight/2));
        int openingSpace = alturaborda/4; //espaco entre o tubo de cima e o de baixo (640/4 = 160)
                                          // MEXER: alturaborda/3 = buraco maior (mais fácil)

        Pipe topPipe = new Pipe(topPipeImage);  // cria o tubo de cima
        topPipe.y = randomPipeY;                // coloca na altura sorteada
        pipes.add(topPipe);                     // adiciona na lista

        Pipe bottomPipe = new Pipe(bottompiPeImage);  // cria o tubo de baixo
        // começa onde o de cima termina + o espaço livre
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }

    // =================================================================
    //  paintComponent: o Java chama sozinho sempre que precisa redesenhar
    //  (e toda vez que a gente chama repaint())
    // =================================================================
    public void paintComponent (Graphics g){ /* o g é o pincel que vai desenhar na tela */
        super.paintComponent(g); /* vai redesenhando o codigo */  // limpa a tela antes
         draw (g); //desenhe = draw

}

    // =================================================================
    //  draw: desenha tudo. A ORDEM importa: o que vem depois fica por cima
    // =================================================================
    public void draw (Graphics g){


// g.drawImage(imagem, x, y, largura, altura, null)
g.drawImage(backgroundImage, 0, 0, larguraborda, alturaborda, null);  // 1º o fundo

//desenha o passaro usando a posicao dele (bird.x e bird.y mudam durante o jogo)
// IMPORTANTE: usar bird.y e NÃO birdY (birdY nunca muda, o pássaro ficaria parado)
g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

//desenha os tubos
// percorre a lista: i = 0, 1, 2... até o último tubo
for (int i = 0; i < pipes.size(); i++) {
    Pipe pipe = pipes.get(i);   // pega o tubo número i
    g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
}

//pontuacao
g.setColor(Color.white);                          // cor do texto
g.setFont(new Font("Arial", Font.PLAIN, 32));     // fonte e tamanho do texto
if (gameOver) {
    // (int) tira a parte decimal: 3.0 vira 3
    g.drawString("Game Over: " + (int) score, 10, 35);  // texto, x, y
}
else {
    g.drawString(String.valueOf((int) score), 10, 35);  // só o número
}
    }

    // =================================================================
    //  move: muda as posições a cada quadro (60x por segundo)
    // =================================================================
    public void move(){
        //passaro
        velocityY += gravity;          // a cada quadro cai um pouco mais rápido (0,1,2,3...)
        bird.y += velocityY;           // aplica a velocidade na posição
        bird.y = Math.max(bird.y, 0); //nao deixa o passaro sair por cima da tela
                                      // Math.max pega o maior: se y ficar negativo, vira 0

        //tubos
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;       // anda 4 pixels para a esquerda

            // se o pássaro passou da ponta direita do tubo e ainda não contou ponto
            // "!" quer dizer "NÃO": !pipe.passed = ainda não passou
            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score += 0.5; //0.5 porque sao 2 tubos (cima e baixo) = 1 ponto
            }

            if (collision(bird, pipe)) {   // bateu no tubo?
                gameOver = true;
            }
        }

        if (bird.y > alturaborda) { //caiu no chao (passou da parte de baixo da tela)
            gameOver = true;
        }
    }

    //verifica se o passaro encostou no tubo
    // dois retângulos se encostam quando se sobrepõem na horizontal E na vertical
    // && = "E": as 4 condições precisam ser verdadeiras
    public boolean collision(Bird a, Pipe b){
        return a.x < b.x + b.width &&    // esquerda do pássaro antes da direita do tubo
               a.x + a.width > b.x &&    // direita do pássaro depois da esquerda do tubo
               a.y < b.y + b.height &&   // topo do pássaro acima da base do tubo
               a.y + a.height > b.y;     // base do pássaro abaixo do topo do tubo
    }

    // =================================================================
    //  actionPerformed: o CORAÇÃO do jogo. O gameLoop chama 60x por segundo
    // =================================================================
    @Override
    public void actionPerformed(ActionEvent e) { //roda a cada quadro do gameLoop
        move();     // 1. mexe tudo
        repaint(); //chama o paintComponent de novo  // 2. redesenha
        if (gameOver) {               // 3. se perdeu, para os timers
            placePipesTimer.stop();
            gameLoop.stop();
        }
    }

    // =================================================================
    //  TECLADO
    // =================================================================
    // keyPressed: roda quando uma tecla é apertada

    //VELOCIDADE DO PULO DO PASSARO
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {   // foi a tecla Espaço?
            velocityY = -12; //pulo (negativo = para cima)
                            // MEXER: -12 = pula mais alto; -6 = pula mais baixo

            if (gameOver) {
                //reinicia o jogo: volta tudo para o começo
                bird.y = birdY;        // pássaro volta para o meio
                velocityY = 0;         // zera a velocidade
                pipes.clear();         // apaga todos os tubos
                score = 0;             // zera os pontos
                gameOver = false;
                gameLoop.start();      // liga os timers de novo
                placePipesTimer.start();
            }
        }
    }

    // estes dois são obrigatórios por causa do "implements KeyListener",
    // mas não usamos, então ficam vazios
    @Override
    public void keyTyped(KeyEvent e) {}   // tecla digitada (letra)

    @Override
    public void keyReleased(KeyEvent e) {} // tecla solta
}

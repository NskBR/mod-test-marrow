# Rasengan 2.10.0 • Minecraft Java 1.21.1

Para mundo individual com Java 21, Fabric Loader 0.18.4 e Fabric API 0.116.7+1.21.1. Mantenha só uma versão deste mod na pasta mods.

K abre e fecha o menu de jutsus. O chakra infinito começa ativo e pode ser desligado. Os custos abaixo só valem no modo normal. A cinematográfica da lava usa o terreno real e adapta o recuo da câmera à distância de renderização. A onda de lava desenha arcos de choque e detritos visuais sem criar entidades físicas. O mod jogável usa Fabric e o servidor integrado.

No menu K, Jutsus em voo permite usar os seis ataques durante voo criativo. A opção não concede voo, não inclui élitros e começa desligada. Investidas e clones seguem a altura do alvo.

## Mira livre

No menu K, ative Mira livre para usar todos os ataques sem selecionar um mob. A direção é registrada ao apertar a tecla. A opção fica salva. No modo livre não há espera extra após concluir um golpe, mas a formação e o deslocamento continuam. Apertos durante o golpe são ignorados.

- G e B explodem no primeiro obstáculo, mob ou ponto final da mira, até 128 blocos.
- R, M e O avançam até 96 blocos. No chão, seguem a direção horizontal. Em voo, acompanham a altura da mira.
- H envia os clones até 80 blocos. Eles podem atacar um mob no caminho e somem ao chegar ao ponto sem inimigos.
- Até três ondas de lava podem processar terreno ao mesmo tempo. A quarta encerra a mais antiga. A animação acompanha o último impacto. Teste com uma cópia do mundo.

## Novas técnicas

- B lança o Rasenshuriken de Lava. Custa 70 a 100 de chakra. A onda atinge mobs em 50 a 120 blocos e pode incendiá-los por 7 segundos.
- No menu, Cratera profunda alterna entre cratera leve (padrão) e profunda (PC forte). A escolha fica salva em config/rasengan-cratera.txt e vale a partir do próximo impacto. A opção profunda escava cerca de 28 blocos no centro com carga máxima em terreno plano. Ela aumenta o volume escavado sem mudar o raio e pode levar mais tempo ou reduzir o FPS. O modo escolhido aparece no HUD com a destruição ligada.
- Destruição de lava no menu controla a cratera e o fogo de B. As duas opções de destruição começam desligadas em cada mundo.
- O alcance de escavação é de 50 a 120 blocos de raio (5 vezes o raio de G na mesma carga), limitado aos chunks carregados durante a passagem da onda. O jogo pula as regiões descarregadas. A escavação avança em anéis a partir do impacto. Cada anel é processado em lotes até terminar, sair do mundo, trocar de dimensão, desarmar ou atingir o limite de ondas simultâneas. Desarmar não restaura blocos nem apaga incêndios. Até 180 focos iniciais de fogo normal podem se espalhar conforme as regras do mundo. Use uma cópia do mundo longe de construções.
- M usa o Rasengan Magnético. Custa 50 a 80 de chakra. Atrai mobs próximos e aplica lentidão forte por 3 a 6 segundos.
- O usa o Odama Rasengan. Custa 60 a 90 de chakra. Durante a corrida a esfera fica acima da cabeça. Com Destruição comum ligada abre uma cratera esférica de 6 a 11 blocos de raio. Aplica 42 a 74 de dano direto e atinge mobs em 6 a 11 blocos.
- A formação básica de R, G, B, M e O leva aproximadamente 1,25 segundo a 20 TPS.

## Multiclones e câmera
- Mire em um mob visível a até 80 blocos e pressione H. Um toque chama dois clones se houver espaço. Segurar adiciona um a cada 0,1 segundo após o selo, até 16. Cada um custa 5 de chakra. Solte H para atacar. Não é preciso gastar chakra para manter a formação.
- Os clones copiam sua skin, correm por terra e atacam o alvo marcado. Eles não quebram blocos. Obstáculos altos e alvos voadores podem impedir o alcance. Após a derrota ou perda do alvo, ou após 8 segundos de perseguição, eles somem em ordem aleatória, um por tick (até 0,8 s a 20 TPS). Durante o ataque, mobs hostis podem mirar nos clones e um golpe basta para dissipar cada um. Em primeira pessoa, os braços acompanham o selo, a carga e o lançamento. Até o último sumir, R e G ficam indisponíveis.
- Para jogar em primeira pessoa, desligue a cinematográfica no menu e use F5 se necessário.

## Teclas
- R usa Rasengan. G lança Rasenshuriken. Com a mira livre desligada, mire primeiro em um mob visível e carregado. O alvo continua travado atrás de paredes. Há três sequências de poses e câmera por técnica.
- Toque para o golpe básico. Segure durante o selo e a formação da esfera para acrescentar até 0,75 segundo de carga. Soltar encerra a carga extra e inicia a finalização da animação. Ao chegar a 100% ou acabar o chakra disponível, a finalização é automática.
- Destruição comum no menu controla R, G, M e O.
- No menu, Concentrar chakra inicia o foco até encher a barra, mover, pular ou atacar. Use a opção com chakra infinito desligado e a barra incompleta enquanto estiver em pé no chão seco, sem voar nem usar itens. Recupera 15 pontos por segundo. O modo passivo recupera 1 por segundo.
- O menu também permite alternar a câmera de ombro e testar os sons.
- Mude as teclas em Opções > Controles > Teclas > Chakra.

## Alcances e dano
O Rasengan alcança até 96 blocos, custa 40 a 70 de chakra e causa 24 a 46 de dano bruto direto. O impacto atinge outros mobs em um raio de 2 a 4 blocos. O boneco sobe degraus de um bloco, mas não planeja caminhos para desviar de abismos.

O Rasenshuriken alcança até 128 blocos, custa 70 a 100 de chakra e persegue o alvo durante o voo. Depois de acertar, o Rasenshuriken mantém as quatro lâminas e se expande durante 1,1 segundo, fica gigante por 0,6 segundo e se desfaz em arcos de vento durante 1,3 segundo. Mova-se ou pule para sair da câmera de impacto. A onda causa até 42 a 68 de dano bruto perto do centro. O raio da onda vai de 10 a 24 blocos e cada alvo recebe um único acerto por onda.

## Atenção ao terreno
Com Destruição comum ativada, os golpes comuns e o Odama podem destruir paredes e gerar crateras permanentes sem drops, inclusive em construções. O raio de quebra nas paredes e no impacto do Rasengan varia de 2 a 4 blocos. No impacto do Rasenshuriken o raio varia de 10 a 24 blocos (até 48 de diâmetro). A escavação pode chegar a 9 blocos abaixo do centro, conforme a altura do impacto, a carga e o terreno. A remoção ocorre em lotes e preserva uma pequena área sob o jogador. A corrida preserva o piso ao abrir a passagem. O impacto pode escavar. Blocos indestrutíveis, líquidos e blocos com entidade de bloco não são removidos diretamente. Blocos dependentes podem cair se perderem o suporte. Teste longe de construções e de animais. O dano em área nos mobs independe da opção de terreno.

## Projeto
Execute gradlew.bat build com JDK 25 para compilar para Java 21. A tarefa verifySounds decodifica os dez OGG usando o leitor de áudio do Minecraft. O áudio de desaparecimento dos clones usa naruto-smoke-clone. O projeto não inclui o modo arena.















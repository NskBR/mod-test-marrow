# Mod Test Marrow

Mod experimental de combate para **Minecraft Java 1.21.1** em mundo individual. A versão 2.10.0 usa Fabric e o servidor integrado. A pasta [Horizonte](experimental/horizonte/LEIA-ME.md) contém um protótipo separado para Blood e Marrow, ainda sem compilação ou integração com o jogo.

## Jogar

Instale Fabric Loader 0.18.4 e Fabric API 0.116.7+1.21.1 com Java 21. Coloque o JAR compilado na pasta de mods e abra um mundo individual.

Pressione **K** para configurar mira livre, voo, chakra infinito, câmera, profundidade e destruição. Segure a tecla de um ataque para aumentar a carga.

| Tecla | Técnica |
| --- | --- |
| R | Rasengan |
| G | Rasenshuriken |
| B | Rasenshuriken de Lava |
| M | Rasengan Magnético |
| O | Odama Rasengan |
| H | Multiclones das Sombras |

**Teste a destruição em uma cópia do mundo.** A lava pode escavar até 120 blocos de raio e iniciar incêndios que se espalham. Desativar a opção não recupera os blocos. Consulte o [guia completo](LEIA-ME.md).

## Compilar e testar

Use um JDK 25 para executar o Gradle Wrapper. O projeto gera bytecode Java 21.

~~~powershell
.\gradlew.bat build
.\gradlew.bat runClient
~~~

No Linux ou macOS, execute `./gradlew build` e `./gradlew runClient`. O JAR fica em `build/libs/`. A compilação inclui a verificação dos dez sons OGG.

## Arquivos e licença

- [Código do mod](src/main/java/br/vortex) e [teste de áudio](src/test/java/br/vortex).
- [MP3 originais](audio/originais) preservados para testes privados. O jogo utiliza os [arquivos OGG](src/main/resources/assets/rasengan/sounds).
- [Gerador auxiliar](tools/generate_sounds.py) para sete efeitos sintéticos. Requer Python 3 e FFmpeg e grava no diretório atual. Execute em uma pasta vazia para não substituir os sons do jogo.

O [texto da licença MIT](LICENSE) cobre o código original. Os MP3, os OGG e os componentes de terceiros não estão abrangidos por essa licença. Mantenha os áudios privados até confirmar os direitos de redistribuição. Projeto independente, sem vínculo oficial com Minecraft, Naruto ou Marrow.

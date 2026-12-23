# Horizonte

Protótipo original de biblioteca Blood para o SDK Marrow v2. Desenha o relevo de um impacto com linhas entre amostras confirmadas. Destina-se a uma visualização técnica em terceira pessoa ou câmera distante. O Minecraft continua responsável pelo terreno normal.

## Estado

Somente código-fonte. O computador de desenvolvimento não tinha blood ou marrow disponíveis no PATH. A compilação e os dois testes de tests.blood estão pendentes. A biblioteca não se conecta ao JAR Fabric e ainda não implementa transporte de rede, registro de eventos, superfícies texturizadas ou alteração do plano de corte e da neblina. A visibilidade efetiva depende do renderizador e da câmera. Nenhum ganho de desempenho foi medido.

## Contrato de integração

1. Incluir o pacote horizonte em um workspace Blood que tenha o pacote marrow do SDK. Confirmar que a versão do compilador é compatível com esse checkout.
2. Criar um Relief com new_relief para cada impacto no cliente. Usar coordenadas inteiras X e Z do centro e o identificador da dimensão. Descartar o estado ao mudar de mundo ou de impacto.
3. No servidor, após terminar a escavação de uma coluna, registrar a altura do primeiro bloco de ar acima do piso. Transmitir apenas as colunas assinadas pelo evento do impacto, espaçadas de oito em oito blocos, com identificador do impacto, dimensão, deslocamentos relativos e altura absoluta. O receptor precisa excluir pacotes antigos e de outras dimensões. Os dados de rede ainda precisam ser implementados na aplicação.
4. No cliente, chamar sample para cada amostra recebida, na mesma thread que detém o cache. Chamar draw no evento WorldRenderInstanced, com as capacidades Core e GpuV2. O SDK interpreta os segmentos em coordenadas relativas à câmera.
5. Executar os testes de validação de limites e de emissão de segmentos com o SimHostV2 antes de testar o cliente real.

## Limites

O raio de entrada é de 120 blocos. O cache tem 961 posições. A malha usa passos de 8, 16 ou 32 blocos conforme a distância horizontal. A câmera precisa estar entre 128 e 1.024 blocos do centro. O módulo não carrega chunks nem lê o mundo por quadro. A geometria representa a última amostra registrada e precisa ser invalidada quando o terreno mudar.

## Servidor experimental

server.blood contém submit_stone_run. O adaptador do servidor ainda precisa validar o impacto, o orçamento de trabalho, as permissões de cada posição, vizinhos e carregamento do chunk, resolver os IDs reais de pedra e ar e passar allowed somente após essas verificações. A função revalida até 48 posições contíguas antes de solicitar fill_box. O valor devolvido indica pedidos, não confirma alterações. O adaptador deve ler a altura final após a confirmação no mundo e enviar as amostras ao cliente. Sem registro de evento nem servidor Marrow ativo neste pacote. Não executar em mundos de uso normal sem validar compilação, permissões e comportamento do host.

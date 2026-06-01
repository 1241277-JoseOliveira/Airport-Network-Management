# Guia de Acesso à Base de Dados (Grupo)

Este projeto está agora configurado para usar um servidor de base de dados H2 remoto partilhado (na nuvem do DEI/ISEP). Isto significa que todos os membros do grupo partilham a **mesma base de dados**, com os mesmos dados, sem precisar de ter a base de dados a correr localmente no próprio computador!

## 1. O que precisam de fazer para o projeto correr?
**Absolutamente nada!** 
O ficheiro `persistence.xml` já foi configurado com a ligação externa do servidor.
Apenas precisam de:
1. Fazer `git pull` para obter a versão mais recente do código (com a ligação remota no `persistence.xml`).
2. Correr o projeto (Bootstrap / Backoffice).

**Nota importante:** A configuração usa um "túnel externo" do DEI, por isso **NÃO precisam de estar ligados à VPN** do ISEP para conseguir usar a aplicação.

## 2. Aceder à Consola H2 (Ver as tabelas e dados)
Se quiserem abrir a base de dados no browser para executar queries SQL ou confirmar se os dados estão lá, devem seguir estes passos:

1. Acedam ao link do H2 Web Frontend do servidor (pedir o link gerado ao responsável que criou o servidor na plataforma do DEI).
2. Na página de login da Consola, preencham com os seguintes dados:
   - **Driver Class**: `org.h2.Driver`
   - **JDBC URL**: `jdbc:h2:tcp://vsgate-s2.dei.isep.ipp.pt:10477/eapliexemplo`
   - **User Name**: `sa`
   - **Password**: *(deixar completamente em branco)*
3. Cliquem em **Connect**.

## 3. Gestão do Servidor (Para o Responsável do Servidor)
* O servidor deve ser mantido **RUNNING** para que os membros do grupo consigam aceder e trabalhar.
* A opção **Auto-create new databases** pode ficar em `DISABLED` (Desativada) depois da base de dados já ter sido criada pela primeira vez, para evitar a criação de base de dados indesejadas por acidente.
* Fiquem atentos ao limite de **DTR (Days To Run)** na plataforma de Virtual Servers do ISEP. Quando os dias estiverem a acabar, o dono do servidor terá de ir ao site clicar em **RESET DTR** para renovar o prazo e evitar que o servidor seja desligado e apagado!

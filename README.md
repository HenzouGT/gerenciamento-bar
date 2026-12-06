# Sistema de Gerenciamento de Bar

Trabalho final da disciplina de Programação Orientada a Objetos — UFMT, 2026.

### Resumo e Configurações

O projeto é uma aplicação desktop Java Swing, com maven, para gerenciar funcionários,
produtos, fornecedores, mesas de sinuca e comandas de um bar. Os dados são armazenados
em um banco PostgreSQL, rodando em um container docker. As configurações 
estão em 'compose.yml'.

O PostgreSQL será disponibilizado com as seguintes configurações:

| Configuração | Valor |
| --- | --- |
| Endereço | `localhost` |
| Porta | `5433` |
| Banco | `gerenciamento_bar` |
| Usuário | `bar_user` |
| Senha | `bar_password` |

Ao iniciar o container, o arquivo com o script sql 'schema.sql' é aplicado automaticamente.

O sistema conta com 6 entidades, funcionario, produto, fornecedor, mesa_sinuca, item_comanda e comanda.
Temos relacionamento N..N entre comanda e produto, logo há a necessidade da tabela item_comanda para
estabeler a relação. 


### Como utilizar o sistema

Ao executar a aplicação, abre-se uma tela com os menus horizontais no topo. A opção *Cadastros* agrupa as 
telas de CRUD das  entidades Funcionários, Produtos, Mesas de Sinuca e Fornecedores. Nelas, O botão novo 
limpa o formulário, ao preencher as informações e clicar em Criar, cria-se aquele registro, ao selecionar
um registro na tabela, mudar as informações e clicar em editar, o registro é atualizado. Além disso podemos 
excluir, ativar e desativar um registro, basta selecioná-los na tabela e clicar no botão respectivo.

O menu *Operações* possui a opção Comanda, que é a tela onde fazemos o gerenciamento das comandas. Ao preencher Cliente e 
escolher um funcionário, podemos iniciar uma comanda (até então sem produtos). Em seguida, podemos selecionar uma comanda
e inserir ou remover produtos, escolhendo o item e a quantidade. Ao trocar o nome do cliente ou o funcionário responsável
podemos clicar em Editar Comanda e atualizar o registro. Ao final, podemos fechar uma comanda, calculando o valor total, ou 
cancelar ela. 

O último menu *Sistema* possui apenas o botão para encerrar a aplicação.


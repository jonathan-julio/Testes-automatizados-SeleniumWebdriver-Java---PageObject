# Testes automatizados SeleniumWebdriver Java + PageObject

Entrega da funcionalidade **editar colaborador** usando Selenium WebDriver, Java, JUnit 5 e o padrão Page Object.

O teste `EditarColaboradorPageObjectTest` faz login, encontra o primeiro usuário cuja coluna **Login** começa com `jonathan` e altera o campo **Nome completo** para `jonathan dd/MM HH:mm`, usando a data e hora locais da execução. Depois clica em **Editar colaborador** e confere o resultado.

## Executar

Na pasta desta tarefa:

```bash
mvn clean test -DpausaMs=1200
```

O parâmetro `-DpausaMs=1200` define uma pausa de 1.200 ms entre as ações, facilitando o acompanhamento da execução. Para alterar ou remover a pausa, use outro valor, como `-DpausaMs=0`.

As credenciais devem ser fornecidas pelas variáveis de ambiente:

```bash
PUBLICUS_LOGIN=seu_login PUBLICUS_SENHA=sua_senha mvn test
```

## Executar pelo F5 no VS Code

Abra **esta pasta da tarefa** no VS Code, e não a pasta pai do repositório. Instale as extensões **Extension Pack for Java** e **Debugger for Java**. Depois pressione `F5` e selecione `Publicus - editar colaborador (F5)`. A configuração em `.vscode/launch.json` executa o mesmo fluxo do teste, abre o Chrome e encerra o navegador ao final.

O Chrome e o acesso à aplicação precisam estar disponíveis. O Selenium Manager baixa o driver automaticamente quando necessário.


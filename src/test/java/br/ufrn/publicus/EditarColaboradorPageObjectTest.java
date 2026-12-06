package br.ufrn.publicus;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import br.ufrn.publicus.pages.*;

class EditarColaboradorPageObjectTest {
    private WebDriver driver;

    /** Permite executar o mesmo fluxo pelo botão F5 do VS Code. */
    public static void main(String[] args) {
        EditarColaboradorPageObjectTest teste = new EditarColaboradorPageObjectTest();
        teste.abrirNavegador();
        try {
            teste.deveAtualizarNomeDoColaboradorLocalizadoPeloLogin();
        } finally {
            teste.fecharNavegador();
        }
    }

    @BeforeEach void abrirNavegador() {
        driver = new ChromeDriver(); driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
    }
    @AfterEach void fecharNavegador() { if (driver != null) driver.quit(); }

    @Test void deveAtualizarNomeDoColaboradorLocalizadoPeloLogin() {
        String novoNome = "jonathan " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        ColaboradoresPage colaboradores = new LoginPage(driver).abrir().entrar(
                Objects.requireNonNull(System.getenv("PUBLICUS_LOGIN"), "Defina PUBLICUS_LOGIN antes de executar o teste."),
                Objects.requireNonNull(System.getenv("PUBLICUS_SENHA"), "Defina PUBLICUS_SENHA antes de executar o teste."));
        EdicaoColaboradorPage edicao = colaboradores.abrirPeloLoginQueComecaCom("jonathan");
        edicao.alterarNomeESalvar(novoNome);
        assertTrue(edicao.nomeFoiSalvo(novoNome), "O novo nome não apareceu na lista após salvar.");
    }
}

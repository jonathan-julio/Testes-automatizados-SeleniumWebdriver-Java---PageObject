package br.ufrn.publicus.pages;

import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final String URL = "https://testeihc.imd.ufrn.br/publicus/#/login";

    public LoginPage(WebDriver driver) { super(driver); }

    public LoginPage abrir() {
        driver.get(URL);
        return this;
    }

    public ColaboradoresPage entrar(String usuario, String senha) {
        enableAccessibility();
        fill("E-mail ou login|Login|Usuário|E-mail", usuario);
        fill("Senha", senha);
        click("Entrar|Acessar");
        wait.until(d -> Boolean.TRUE.equals(js("""
          const t=(document.body.innerText||'').toLowerCase();
          return t.includes('colaboradores') || t.includes('não existe nenhum usuário ativo') || t.includes('usuário ou senha');
        """)));
        return new ColaboradoresPage(driver);
    }
}

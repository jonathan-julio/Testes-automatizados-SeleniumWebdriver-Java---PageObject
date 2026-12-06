package br.ufrn.publicus.pages;

import org.openqa.selenium.WebDriver;

public class EdicaoColaboradorPage extends BasePage {
    public EdicaoColaboradorPage(WebDriver driver) {
        super(driver);
        wait.until(d -> existeCampo("Nome completo") || existeCampo("Nome"));
    }

    private boolean existeCampo(String label) {
        return Boolean.TRUE.equals(js("""
          const p=arguments[0].toLowerCase();
          return [...document.querySelectorAll('input,textarea')].some(e=>e.getClientRects().length&&((e.getAttribute('aria-label')||'')+' '+(e.getAttribute('placeholder')||'')).toLowerCase().includes(p));
        """, label));
    }
    public void alterarNomeESalvar(String novoNome) {
        fill("Nome completo|Nome", novoNome);
        // No formulário de edição do Publicus, o botão de submissão se chama
        // "Editar colaborador" (não "Salvar").
        clickButton("Editar colaborador");
        // Só considera concluído quando o formulário desaparece e o novo nome
        // aparece na lista após o retorno da aplicação.
        wait.until(d -> !existeCampo("Nome completo"));
        // Após confirmar, o Publicus retorna para a tela inicial. Reabrimos
        // Colaboradores antes de validar o registro atualizado.
        enableAccessibility();
        click("Colaboradores|Colaborador");
        wait.until(d -> nomeVisivel(novoNome));
    }

    public boolean nomeFoiSalvo(String nome) { return nomeVisivel(nome); }

    private boolean nomeVisivel(String nome) {
        return Boolean.TRUE.equals(js("""
          const n=arguments[0].trim().toLowerCase(), roots=[document];
          for(const root of roots){
            for(const e of root.querySelectorAll('*')){
              if(e.shadowRoot) roots.push(e.shadowRoot);
              const v=[e.getAttribute('aria-label'),e.getAttribute('title'),e.value,e.innerText,e.textContent].filter(Boolean).join(' ').toLowerCase();
              if(e.getClientRects().length&&v.includes(n)) return true;
            }
          }
          return false;
        """, nome));
    }

}

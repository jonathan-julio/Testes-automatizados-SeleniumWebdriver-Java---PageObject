package br.ufrn.publicus.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;

public class ColaboradoresPage extends BasePage {
  public ColaboradoresPage(WebDriver driver) {
    super(driver);
  }

  /**
   * Localiza o usuário pela coluna Login, não pelo nome exibido do colaborador.
   */
  public EdicaoColaboradorPage abrirPeloLoginQueComecaCom(String prefixo) {
    enableAccessibility();
    // Após o login o Publicus pode abrir o painel inicial, sem carregar a lista.
    // Abre explicitamente o menu de colaboradores antes de procurar o cadastro.
    if (!existeTexto(prefixo)) {
      click("Colaboradores|Colaborador");
      wait.until(d -> existeTexto(prefixo));
    }
    WebElement row = wait.until(d -> (WebElement) js(
        """
              const p=arguments[0].trim().toLowerCase(), roots=[document], all=[];
              for(const root of roots){ for(const e of root.querySelectorAll('*')){ all.push(e); if(e.shadowRoot) roots.push(e.shadowRoot); } }
              const text=e=>[e.getAttribute('aria-label'),e.getAttribute('title'),e.value,e.innerText,e.textContent].filter(Boolean).join(' ').trim();
              const candidatos=all.filter(e=>e.getClientRects().length&&text(e).toLowerCase().split(/\\s+/).some(v=>v===p||v.startsWith(p))&&text(e).length<180);
              candidatos.sort((a,b)=>{
                const at=text(a).toLowerCase(), bt=text(b).toLowerCase();
                return (at===p?0:1)-(bt===p?0:1);
              });
              return candidatos[0]||null;
            """,
        prefixo));
    WebElement action = (WebElement) js(
        """
              const row=arguments[0], center=row.getBoundingClientRect().top+row.getBoundingClientRect().height/2;
              const norm=s=>(s||'').trim().replace(/\\s+/g,' ').toLowerCase();
              const visible=[...document.querySelectorAll('*')].filter(e=>e.getClientRects().length&&getComputedStyle(e).visibility!=='hidden');
              const label=e=>norm([e.getAttribute('aria-label'),e.getAttribute('title'),e.children.length===0?e.textContent:''].filter(Boolean).join(' '));
              const semantic=e=>e.closest('flt-semantics[aria-label],flt-semantics[role]')||e;
              const buttons=[...new Set(visible.filter(e=>
                /^editar( colaborador)?$/.test(label(e)) || e.matches('button,[role="button"],flt-semantics[role="button"]')
              ).map(semantic))];
              if(!buttons.length){
                // O Publicus pode renderizar o lápis como SVG sem role, aria-label ou texto.
                const ry=row.getBoundingClientRect(), icons=[...document.querySelectorAll('svg,path')].filter(e=>{
                  const r=e.getBoundingClientRect(); return r.width>0&&r.height>0&&Math.abs(r.top+r.height/2-center)<Math.max(ry.height*1.5,35);
                });
                if(!icons.length)return null;
                icons.sort((a,b)=>b.getBoundingClientRect().left-a.getBoundingClientRect().left);
                const icon=icons[0], target=icon.closest('button,[role="button"],flt-semantics')||icon;
                return target;
              }
              buttons.sort((a,b)=>{
                const ar=a.getBoundingClientRect(), br=b.getBoundingClientRect();
                const ad=Math.abs(ar.top+ar.height/2-center), bd=Math.abs(br.top+br.height/2-center);
                // Dentro da linha, o lápis costuma ser a ação mais à direita.
                return ad-bd || br.left-ar.left;
              });
              return buttons[0];
            """,
        row);
    if (action == null)
      throw new NoSuchElementException("Ícone de edição não encontrado na linha do colaborador.");
    new Actions(driver).moveToElement(action).click().perform();
    return new EdicaoColaboradorPage(driver);
  }

  private boolean existeTexto(String texto) {
    return Boolean.TRUE.equals(
        js("""
              const p=arguments[0].trim().toLowerCase();
              const roots=[document];
              for(const root of roots){
                for(const e of root.querySelectorAll('*')){
                  if(e.shadowRoot) roots.push(e.shadowRoot);
                  const value=[e.getAttribute('aria-label'),e.getAttribute('title'),e.value,e.innerText,e.textContent].filter(Boolean).join(' ').trim().toLowerCase();
                  if(e.getClientRects().length&&value.split(/\\s+/).some(v=>v===p||v.startsWith(p))) return true;
                }
              }
              return false;
            """,
            texto));
  }
}

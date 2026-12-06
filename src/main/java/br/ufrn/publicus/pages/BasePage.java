package br.ufrn.publicus.pages;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final long pausaMs;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.pausaMs = Long.parseLong(System.getProperty("pausaMs", "700"));
    }

    protected Object js(String script, Object... args) { return ((JavascriptExecutor) driver).executeScript(script, args); }

    protected WebElement byLabel(String labels) {
        return wait.until(d -> {
            WebElement element = (WebElement) js("""
                const norm=s=>(s||'').trim().replace(/\\s+/g,' ').toLowerCase();
                const labels=arguments[0].split('|').map(norm), roots=[document];
                for(const root of roots){ for(const e of root.querySelectorAll('*')){
                  if(e.shadowRoot) roots.push(e.shadowRoot);
                  const values=[e.getAttribute('aria-label'),e.getAttribute('placeholder'),e.getAttribute('title'),e.value,e.children.length===0?e.textContent:''];
                  if(e.getClientRects().length && values.some(v=>labels.some(l=>{const x=norm(v);return x===l||x.startsWith(l+' ')||x.startsWith(l+':')}))) return e.closest('flt-semantics')||e;
                }} return null;
                """, labels);
            return element != null && element.isDisplayed() ? element : null;
        });
    }

    protected void click(String labels) {
        WebElement element = byLabel(labels);
        new Actions(driver).moveToElement(element).click().perform();
        pausar();
    }

    protected void clickButton(String labels) {
        WebElement element = wait.until(d -> (WebElement) js("""
          const norm=s=>(s||'').trim().replace(/\\s+/g,' ').toLowerCase();
          const wanted=arguments[0].split('|').map(norm), roots=[document], candidates=[];
          for(const root of roots){
            for(const e of root.querySelectorAll('*')){
              if(e.shadowRoot) roots.push(e.shadowRoot);
              const value=norm([e.getAttribute('aria-label'),e.getAttribute('title'),e.children.length===0?e.textContent:''].filter(Boolean).join(' '));
              const clickable=e.matches('button,[role="button"],flt-semantics[role="button"]') || e.closest('flt-semantics[role="button"]');
              if(e.getClientRects().length&&clickable&&wanted.some(w=>value===w||value.startsWith(w+' '))) candidates.push(e.closest('flt-semantics[role="button"]')||e);
            }
          }
          return candidates[0]||null;
        """, labels));
        new Actions(driver).moveToElement(element).click().perform();
        pausar();
    }
    protected void fill(String labels, String value) {
        WebElement input = wait.until(d -> (WebElement) js("""
          const n=s=>(s||'').trim().toLowerCase(), ls=arguments[0].split('|').map(n);
          return [...document.querySelectorAll('input,textarea')].find(e=>e.getClientRects().length&&ls.includes(n(e.getAttribute('aria-label'))))||null;
        """, labels));
        input.click();
        // No Flutter Web, clear() pode não disparar corretamente a edição do
        // campo. Selecionamos todo o conteúdo pelo teclado e apagamos antes de digitar.
        input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.sendKeys(value);
        wait.until(d -> value.equals(input.getAttribute("value")));
        pausar();
    }

    private void pausar() {
        if (pausaMs <= 0) return;
        try { Thread.sleep(pausaMs); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(e); }
    }

    protected void enableAccessibility() {
        wait.until(d -> Boolean.TRUE.equals(js("""
          const roots=[document]; let ok=false;
          for(const r of roots){const p=r.querySelector('flt-semantics-placeholder,[aria-label="Enable accessibility"]'); if(p){p.click();return true;} if(r.querySelector('flt-semantics,input,button'))ok=true; for(const e of r.querySelectorAll('*'))if(e.shadowRoot)roots.push(e.shadowRoot);} return ok;
        """)));
    }
}

import { Injectable } from '@angular/core';
@Injectable({
  providedIn: 'root'
})
export class ImpresionService {
  imprimirElemento(idElemento: string, titulo: string): void {
    const origen = document.getElementById(idElemento);

    if (!origen) {
      return;
    }

    const marco = this.crearMarcoOculto();
    const documentoMarco = marco.contentDocument;

    if (!documentoMarco) {
      marco.remove();
      return;
    }

    documentoMarco.title = titulo;
    documentoMarco.body.style.margin = '30px';

    const hojasCopiadas = this.copiarEstilos(documentoMarco);

    documentoMarco.body.innerHTML = origen.innerHTML;

    Promise.all(hojasCopiadas).then(() => {
      marco.contentWindow?.focus();
      marco.contentWindow?.print();
      setTimeout(() => marco.remove(), 1000);
    });
  }

  private crearMarcoOculto(): HTMLIFrameElement {

    const marco = document.createElement('iframe');

    marco.style.position = 'fixed';
    marco.style.width = '0';
    marco.style.height = '0';
    marco.style.border = '0';

    document.body.appendChild(marco);

    return marco;
  }

  private copiarEstilos(destino: Document): Promise<void>[] {
    const pendientes: Promise<void>[] = [];
    document
      .querySelectorAll('style, link[rel="stylesheet"]')
      .forEach(estilo => {

        const copia = estilo.cloneNode(true) as HTMLElement;

        if (copia.tagName === 'LINK') {
          pendientes.push(new Promise<void>(resolver => {
            copia.addEventListener('load', () => resolver());
            copia.addEventListener('error', () => resolver());
          }));
        }

        destino.head.appendChild(copia);
      });

    return pendientes;
  }
}

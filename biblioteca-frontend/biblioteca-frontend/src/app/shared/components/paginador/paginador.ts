import { Component, EventEmitter, Input, Output } from '@angular/core';

const PAGINAS_VISIBLES = 5;
@Component({
  selector: 'app-paginador',
  standalone: true,
  imports: [],
  templateUrl: './paginador.html',
  styleUrl: './paginador.css',
})
export class Paginador {

  @Input({ required: true }) pagina = 1;
  @Input({ required: true }) totalPaginas = 1;

  @Output() paginaChange = new EventEmitter<number>();
  private get totalEfectivo(): number {
    return Math.max(PAGINAS_VISIBLES, this.totalPaginas);
  }
  
  get paginas(): number[] {

    const total = this.totalEfectivo;
    const cantidad = Math.min(PAGINAS_VISIBLES, total);
    const actual = Math.min(Math.max(1, this.pagina), total);

    let inicio = actual - Math.floor(cantidad / 2);
    inicio = Math.max(1, Math.min(inicio, total - cantidad + 1));

    return Array.from({ length: cantidad }, (_, i) => inicio + i);
  }

  get esPrimera(): boolean {
    return this.pagina <= 1;
  }

  get esUltima(): boolean {
    return this.pagina >= this.totalEfectivo;
  }

  irA(pagina: number): void {

    if (pagina < 1 || pagina > this.totalEfectivo) {
      return;
    }

    if (pagina === this.pagina) {
      return;
    }

    this.paginaChange.emit(pagina);
  }
}

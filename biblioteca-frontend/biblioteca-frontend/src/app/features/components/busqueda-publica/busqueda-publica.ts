import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { BusquedaPublicaService } from '../../services/busqueda-publica.service';
import { EjemplarDigital, OpcionCombo } from '../../model/busqueda-publica.model';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-busqueda-publica',
  imports: [FormsModule, RouterLink, Paginador],
  templateUrl: './busqueda-publica.html',
  styleUrl: './busqueda-publica.css',
})
export class BusquedaPublica implements OnInit {

  private servicio = inject(BusquedaPublicaService);
  private notificaciones = inject(NotificacionesService);

  areas: OpcionCombo[] = [];
  editoriales: OpcionCombo[] = [];
  tipos: OpcionCombo[] = [];

  titulo = '';
  autor = '';
  coda: number | null = null;
  code: number | null = null;
  codtipo: number | null = null;

  resultados: EjemplarDigital[] = [];
  total = 0;
  totalPaginas = 1;
  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  ngOnInit(): void {
    this.servicio.areas().subscribe({ next: r => (this.areas = r) });
    this.servicio.editoriales().subscribe({ next: r => (this.editoriales = r) });
    this.servicio.tipos().subscribe({ next: r => (this.tipos = r) });
    this.buscar();
  }

  buscar(): void {
    this.pagina = 1;
    this.cargar();
  }

  cambiarPagina(p: number): void {
    this.pagina = p;
    this.cargar();
  }

  private cargar(): void {
    this.servicio.buscar({
      titulo: this.titulo,
      autor: this.autor,
      coda: this.coda,
      code: this.code,
      codtipo: this.codtipo,
      pagina: this.pagina,
    }).subscribe({
      next: r => {
        this.resultados = r.contenido;
        this.total = r.total;
        this.totalPaginas = r.totalPaginas;
        this.pagina = r.pagina;
      },
      error: () => this.notificaciones.mostrar(
        'No se pudo realizar la búsqueda. Verifique la conexión con el backend.', 'error'),
    });
  }
  numero(indice: number): number {
    return (this.pagina - 1) * this.elementosPorPagina + indice + 1;
  }
}
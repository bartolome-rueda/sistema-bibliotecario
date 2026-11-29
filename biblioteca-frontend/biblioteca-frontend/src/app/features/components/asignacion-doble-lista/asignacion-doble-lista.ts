import { Component, OnInit, inject, input } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AsignacionesService } from '../../services/asignaciones.service';
import { Hijo, ModoAsignacion, Padre } from '../../model/asignacion.model';

import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-asignacion-doble-lista',
  imports: [FormsModule, Paginador],
  templateUrl: './asignacion-doble-lista.html',
  styleUrl: './asignacion-doble-lista.css',
})
export class AsignacionDobleLista implements OnInit {
  tipo = input.required<string>();
  titulo = input.required<string>();
  tituloPadres = input.required<string>();
  tituloHijos = input.required<string>();
  detallePadres = input<string>('');
  detalleHijos = input<string>('');

  private asignaciones = inject(AsignacionesService);
  private notificaciones = inject(NotificacionesService);

  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  padres: Padre[] = [];
  filtroPadres = '';
  paginaPadres = 1;
  padreSeleccionado: Padre | null = null;

  hijos: Hijo[] = [];
  filtroHijos = '';
  modo: ModoAsignacion = 'todos';
  paginaHijos = 1;

  ngOnInit(): void {
    this.cargarPadres();
  }

  get totalPaginasPadres(): number {
    return Math.max(1, Math.ceil(this.padres.length / this.elementosPorPagina));
  }

  get padresPagina(): Padre[] {
    const inicio = (this.paginaPadres - 1) * this.elementosPorPagina;
    return this.padres.slice(inicio, inicio + this.elementosPorPagina);
  }

  get totalPaginasHijos(): number {
    return Math.max(1, Math.ceil(this.hijos.length / this.elementosPorPagina));
  }

  get hijosPagina(): Hijo[] {
    const inicio = (this.paginaHijos - 1) * this.elementosPorPagina;
    return this.hijos.slice(inicio, inicio + this.elementosPorPagina);
  }

  irAPaginaPadres(pagina: number): void {
    if (pagina >= 1) {
      this.paginaPadres = pagina;
    }
  }

  irAPaginaHijos(pagina: number): void {
    if (pagina >= 1) { 
      this.paginaHijos = pagina;
    }
  }

  cargarPadres(): void {
    this.asignaciones.padres(this.tipo(), this.filtroPadres).subscribe({
      next: (r) => {
        this.padres = r;
        this.paginaPadres = 1;
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudo cargar la lista. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  seleccionarPadre(padre: Padre): void {
    this.padreSeleccionado = padre;
    this.cargarHijos(false);
  }

  cargarHijos(conservarPagina: boolean): void {
    if (!this.padreSeleccionado) {
      this.hijos = [];
      return;
    }

    const paginaActual = this.paginaHijos;
    this.asignaciones.hijos(this.tipo(), this.padreSeleccionado.id, this.filtroHijos, this.modo).subscribe({
      next: (r) => {
        this.hijos = r;
        this.paginaHijos = conservarPagina ? Math.min(paginaActual, this.totalPaginasHijos) : 1;
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudo cargar la lista de asignaciones.', 'error');
      }
    });
  }

  cambiarModo(modo: ModoAsignacion): void {
    this.modo = modo;
    this.cargarHijos(false);
  }

  alternar(hijo: Hijo, evento: Event): void {
    if (!this.padreSeleccionado) {
      return;
    }

    const casilla = evento.target as HTMLInputElement;
    const padre = this.padreSeleccionado.id;

    const peticion = hijo.asignado
      ? this.asignaciones.quitar(this.tipo(), padre, hijo.id)
      : this.asignaciones.asignar(this.tipo(), padre, hijo.id);

    peticion.subscribe({
      next: () => {
        this.notificaciones.mostrar(
          hijo.asignado ? 'Asignación quitada.' : 'Asignación guardada.',
          'exito'
        );
        this.cargarHijos(true);
      },
      error: (e) => {
        console.error(e);
        casilla.checked = hijo.asignado;   // vuelve a su estado real
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo guardar la asignación.', 'error');
        this.cargarHijos(true);
      }
    });
  }
}

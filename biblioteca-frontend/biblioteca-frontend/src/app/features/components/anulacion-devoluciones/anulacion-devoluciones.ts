import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { DevolucionesService } from '../../services/devoluciones.service';
import { DetalleDevolucion, Devolucion, EstadoFiltro } from '../../model/circulacion.model';

import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-anulacion-devoluciones',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './anulacion-devoluciones.html',
})
export class AnulacionDevoluciones implements OnInit {
  private devolucionesService = inject(DevolucionesService);
  private notificaciones = inject(NotificacionesService);

  devoluciones: Devolucion[] = [];
  fechaInicio = '';
  fechaFin = '';
  estudianteFiltro = '';
  estadoFiltro: EstadoFiltro = 'activos';
  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  devolucionSeleccionada: Devolucion | null = null;
  detalle: DetalleDevolucion[] = [];
  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.devoluciones.length / this.elementosPorPagina));
  }

  get devolucionesPagina(): Devolucion[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.devoluciones.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {
    this.devolucionesService.listar({
      inicio: this.fechaInicio,
      fin: this.fechaFin,
      estudiante: this.estudianteFiltro,
      estado: this.estadoFiltro
    }).subscribe({
      next: (r) => {
        this.devoluciones = r;
        this.pagina = 1;
        if (this.devolucionSeleccionada && !r.some(d => d.codd === this.devolucionSeleccionada!.codd)) {
          this.devolucionSeleccionada = null;
          this.detalle = [];
        }
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudieron cargar las devoluciones. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  cambiarEstadoFiltro(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.cargar();
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1) {   // el paginador ya limita al máximo que dibuja; una página sin datos muestra "sin resultados"
      this.pagina = pagina;
    }
  }

  seleccionar(devolucion: Devolucion): void {
    this.devolucionSeleccionada = devolucion;
    this.devolucionesService.detalle(devolucion.codd).subscribe({
      next: (r) => (this.detalle = r),
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudo cargar el detalle de la devolución.', 'error');
      }
    });
  }

  solicitarAnular(devolucion: Devolucion): void {
    this.pedirConfirmacion(
      '¿Seguro de Anular la Devolución? Los ejemplares volverán a estado prestado.',
      () => this.anular(devolucion)
    );
  }

  private anular(devolucion: Devolucion): void {
    this.devolucionesService.anular(devolucion.codd).subscribe({
      next: () => {
        this.notificaciones.mostrar('Devolución anulada correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo anular la Devolución.', 'error');
      }
    });
  }

  private pedirConfirmacion(mensaje: string, accion: () => void): void {
    this.mensajeConfirmacion = mensaje;
    this.accionConfirmada = accion;
    this.mostrarConfirmacion = true;
  }

  onConfirmar(): void {
    this.mostrarConfirmacion = false;
    this.accionConfirmada?.();
    this.accionConfirmada = null;
  }

  onCancelarConfirmacion(): void {
    this.mostrarConfirmacion = false;
    this.accionConfirmada = null;
  }
}

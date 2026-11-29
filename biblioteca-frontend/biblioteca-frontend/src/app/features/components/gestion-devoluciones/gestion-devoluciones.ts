import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { DevolucionesService } from '../../services/devoluciones.service';
import { PrestamosService } from '../../services/prestamos.service';
import { DetallePrestamo, EstadoPrestamoFiltro, Prestamo } from '../../model/circulacion.model';

import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-gestion-devoluciones',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-devoluciones.html',
  styleUrl: './gestion-devoluciones.css',
})
export class GestionDevoluciones implements OnInit {

  private devolucionesService = inject(DevolucionesService);
  private prestamosService = inject(PrestamosService);
  private notificaciones = inject(NotificacionesService);

  prestamos: Prestamo[] = [];
  fechaInicio = '';
  fechaFin = '';
  estudianteFiltro = '';
  inventarioFiltro = '';
  estadoFiltro: EstadoPrestamoFiltro = 'prestados';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  prestamoSeleccionado: Prestamo | null = null;
  detalle: DetallePrestamo[] = [];
  marcados = new Set<number>();

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.prestamos.length / this.elementosPorPagina));
  }

  get prestamosPagina(): Prestamo[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.prestamos.slice(inicio, inicio + this.elementosPorPagina);
  }

  get hayMarcados(): boolean {
    return this.marcados.size > 0;
  }

  cargar(): void {
    this.devolucionesService.listarPrestamos({
      inicio: this.fechaInicio,
      fin: this.fechaFin,
      estudiante: this.estudianteFiltro,
      codinv: this.inventarioFiltro,
      estado: this.estadoFiltro
    }).subscribe({
      next: (r) => {
        this.prestamos = r;
        this.pagina = 1;
        if (this.prestamoSeleccionado && !r.some(p => p.codp === this.prestamoSeleccionado!.codp)) {
          this.prestamoSeleccionado = null;
          this.detalle = [];
          this.marcados.clear();
        }
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudieron cargar los préstamos. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  cambiarEstadoFiltro(estado: EstadoPrestamoFiltro): void {
    this.estadoFiltro = estado;
    this.cargar();
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1) { 
      this.pagina = pagina;
    }
  }
  tipoTexto(tipo: number): string {
    return tipo === 1 ? 'Domicilio' : 'Sala';
  }

  seleccionar(prestamo: Prestamo): void {
    this.prestamoSeleccionado = prestamo;
    this.cargarDetalle();
  }

  private cargarDetalle(): void {
    this.marcados.clear();

    if (!this.prestamoSeleccionado) {
      this.detalle = [];
      return;
    }

    this.prestamosService.detalle(this.prestamoSeleccionado.codp).subscribe({
      next: (r) => (this.detalle = r),
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudo cargar el detalle del préstamo.', 'error');
      }
    });
  }

  alternarMarca(codinv: number): void {
    if (this.marcados.has(codinv)) {
      this.marcados.delete(codinv);
    } else {
      this.marcados.add(codinv);
    }
  }

  solicitarGuardar(): void {
    if (!this.prestamoSeleccionado) {
      this.notificaciones.mostrar('Seleccione un Préstamo.', 'error');
      return;
    }
    if (!this.hayMarcados) {
      this.notificaciones.mostrar('Marque al menos un ejemplar para devolver.', 'error');
      return;
    }
    this.pedirConfirmacion('¿Seguro de guardar la Devolución?', () => this.guardar());
  }

  private guardar(): void {
    if (!this.prestamoSeleccionado) {
      return;
    }

    this.devolucionesService.registrar({
      codp: this.prestamoSeleccionado.codp,
      ejemplares: Array.from(this.marcados)
    }).subscribe({
      next: () => {
        this.notificaciones.mostrar('Devolución registrada correctamente.', 'exito');
        this.cargarDetalle();
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo registrar la Devolución.', 'error');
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

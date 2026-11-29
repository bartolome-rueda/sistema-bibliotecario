import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { PrestamosService } from '../../services/prestamos.service';
import {
  DetallePrestamo,
  EjemplarLibre,
  Estudiante,
  EstadoFiltro,
  Prestamo
} from '../../model/circulacion.model';

import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';
import { ImpresionService } from '../../../shared/services/impresion.service';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-gestion-prestamos',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-prestamos.html',
  styleUrl: './gestion-prestamos.css',
})
export class GestionPrestamos implements OnInit {

  private prestamosService = inject(PrestamosService);
  private notificaciones = inject(NotificacionesService);
  private impresion = inject(ImpresionService);

  prestamos: Prestamo[] = [];
  fechaInicio = '';
  fechaFin = '';
  estudianteFiltro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;
  prestamoSeleccionado: Prestamo | null = null;
  detalle: DetallePrestamo[] = [];

  mostrarFormulario = false;
  estudiantes: Estudiante[] = [];
  ejemplaresLibres: EjemplarLibre[] = [];

  fechaForm = '';
  iniForm = '';
  finForm = '';
  tipoForm = 1;
  ciForm: number | null = null;
  filasForm: (number | null)[] = [null];
  mostrarComprobante = false;
  comprobante: Prestamo | null = null;
  comprobanteDetalle: DetallePrestamo[] = [];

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

  cargar(): void {
    this.prestamosService.listar({
      inicio: this.fechaInicio,
      fin: this.fechaFin,
      estudiante: this.estudianteFiltro,
      estado: this.estadoFiltro
    }).subscribe({
      next: (r) => {
        this.prestamos = r;
        this.pagina = 1;
        if (this.prestamoSeleccionado && !r.some(p => p.codp === this.prestamoSeleccionado!.codp)) {
          this.prestamoSeleccionado = null;
          this.detalle = [];
        }
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudieron cargar los préstamos. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  cambiarEstadoFiltro(estado: EstadoFiltro): void {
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

  nuevoPrestamo(): void {
    const hoy = this.hoy();
    this.fechaForm = hoy;
    this.iniForm = hoy;
    this.finForm = hoy;
    this.tipoForm = 1;
    this.ciForm = null;
    this.filasForm = [null];

    this.prestamosService.listarEstudiantes().subscribe({
      next: (r) => (this.estudiantes = r),
      error: () => this.notificaciones.mostrar('No se pudo cargar la lista de estudiantes.', 'error')
    });

    this.prestamosService.listarEjemplaresLibres().subscribe({
      next: (r) => (this.ejemplaresLibres = r),
      error: () => this.notificaciones.mostrar('No se pudo cargar la lista de ejemplares libres.', 'error')
    });

    this.mostrarFormulario = true;
  }

  agregarFila(): void {
    this.filasForm = [...this.filasForm, null];
  }

  quitarFila(indice: number): void {
    this.filasForm = this.filasForm.filter((_, i) => i !== indice);
    if (this.filasForm.length === 0) {
      this.filasForm = [null];
    }
  }

  cambiarFila(indice: number, codinv: number | null): void {
    this.filasForm = this.filasForm.map((v, i) => (i === indice ? codinv : v));
  }

  opcionesFila(indice: number): EjemplarLibre[] {
    const elegidos = this.filasForm.filter((v, i) => v !== null && i !== indice);
    return this.ejemplaresLibres.filter(e => !elegidos.includes(e.codinv));
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {

    if (this.ciForm === null) {
      this.notificaciones.mostrar('Seleccione el estudiante.', 'error');
      return;
    }
    if (!this.fechaForm || !this.iniForm || !this.finForm) {
      this.notificaciones.mostrar('Complete las fechas del préstamo.', 'error');
      return;
    }
    if (this.finForm < this.iniForm) {
      this.notificaciones.mostrar('La fecha fin no puede ser anterior a la fecha de inicio.', 'error');
      return;
    }
    if (this.filasForm.filter(v => v !== null).length === 0) {
      this.notificaciones.mostrar('Seleccione al menos un ejemplar.', 'error');
      return;
    }

    this.pedirConfirmacion('¿Seguro de guardar el nuevo Préstamo?', () => this.guardar());
  }

  private guardar(): void {

    this.prestamosService.registrar({
      fecha: this.fechaForm,
      fini: this.iniForm,
      ffin: this.finForm,
      tipopres: Number(this.tipoForm),
      ci: this.ciForm as number,
      ejemplares: this.filasForm.filter((v): v is number => v !== null)
    }).subscribe({
      next: () => {
        this.notificaciones.mostrar('Préstamo registrado correctamente.', 'exito');
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo registrar el Préstamo.', 'error');
      }
    });
  }

  solicitarEliminar(prestamo: Prestamo): void {
    this.pedirConfirmacion('¿Seguro de Eliminar el Préstamo ?', () => this.eliminar(prestamo));
  }

  private eliminar(prestamo: Prestamo): void {
    this.prestamosService.eliminar(prestamo.codp).subscribe({
      next: () => {
        this.notificaciones.mostrar('Préstamo eliminado correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo eliminar el Préstamo.', 'error');
      }
    });
  }

  verComprobante(prestamo: Prestamo): void {
    this.prestamosService.detalle(prestamo.codp).subscribe({
      next: (r) => {
        this.comprobante = prestamo;
        this.comprobanteDetalle = r;
        this.mostrarComprobante = true;
      },
      error: () => this.notificaciones.mostrar('No se pudo cargar el comprobante.', 'error')
    });
  }

  imprimirComprobante(): void {
    this.impresion.imprimirElemento('comprobante-prestamo', 'Comprobante de Préstamo');
  }

  cerrarComprobante(): void {
    this.mostrarComprobante = false;
  }

  private hoy(): string {
    const d = new Date();
    const mes = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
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

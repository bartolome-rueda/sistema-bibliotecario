import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TiposService } from '../../services/tipos.service';
import { Tipo } from '../../model/tipo.model';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-gestion-tipos',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-tipos.html',
  styleUrl: './gestion-tipos.css',
})
export class GestionTipos implements OnInit {

  private tiposService = inject(TiposService);
  private notificacionesService = inject(NotificacionesService);

  tipos: Tipo[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<Tipo> = { nombre: '', sw: 0 };

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.tiposFiltradas.length / this.elementosPorPagina));
  }

  get tiposFiltradas(): Tipo[] {
    return this.tipos;
  }

  get tiposPagina(): Tipo[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.tiposFiltradas.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {

    this.tiposService.listar(this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.tipos = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar los Tipos. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {

    if (!this.filtro.trim()) {
      this.cargar();
      return;
    }

    this.tiposService.buscar(this.filtro, this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.tipos = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo realizar la búsqueda.', 'error');
      }
    });
  }

  cambiarEstadoFiltro(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.filtro = '';
    this.cargar();
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1) {   // el paginador ya limita al máximo que dibuja; una página sin datos muestra "sin resultados"
      this.pagina = pagina;
    }
  }

  nueva(): void {
    this.modoEdicion = false;
    this.form = { nombre: '', sw: 0 };
    this.mostrarFormulario = true;
  }

  editar(tipo: Tipo): void {
    this.modoEdicion = true;
    this.form = { ...tipo };
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {

    if (!this.form.nombre?.trim()) {
      this.mostrarMensaje('El nombre del Tipo es obligatorio.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del Tipo?' : '¿Seguro de guardar la nueva tipo?',
      () => this.guardar()
    );
  }

  private guardar(): void {

    const operacion = this.modoEdicion
      ? this.tiposService.modificar((this.form as Tipo).codtipo, this.form)
      : this.tiposService.registrar(this.form);

    operacion.subscribe({
      next: () => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Tipo modificada correctamente.' : 'Tipo registrada correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar el Tipo.', 'error');
      }
    });
  }

  solicitarEliminar(tipo: Tipo): void {
    this.pedirConfirmacion(
      `¿Seguro de eliminar el tipo "${tipo.nombre}"?`,
      () => this.eliminar(tipo)
    );
  }

  private eliminar(tipo: Tipo): void {
    this.tiposService.eliminar(tipo.codtipo).subscribe({
      next: () => {
        this.mostrarMensaje('Tipo dada de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja el Tipo.', 'error');
      }
    });
  }

  solicitarHabilitar(tipo: Tipo): void {
    this.pedirConfirmacion(
      `¿Seguro de habilitar el Tipo "${tipo.nombre}"?`,
      () => this.habilitar(tipo)
    );
  }

  private habilitar(tipo: Tipo): void {
    this.tiposService.habilitar(tipo.codtipo).subscribe({
      next: () => {
        this.mostrarMensaje('Tipo habilitada correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar el Tipo.', 'error');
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

  private mostrarMensaje(texto: string, tipo: 'exito' | 'error'): void {
     this.notificacionesService.mostrar(texto, tipo);
  }
}

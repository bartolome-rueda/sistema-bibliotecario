import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AreasService } from '../../services/areas.service';
import { Area } from '../../model/area.model';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-gestion-areas',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-areas.html',
  styleUrl: './gestion-areas.css',
})
export class GestionAreas implements OnInit {

  private areasService = inject(AreasService);
  private notificacionesService = inject(NotificacionesService);

  areas: Area[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<Area> = { nombre: '' };

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.areasFiltradas.length / this.elementosPorPagina));
  }

  get areasFiltradas(): Area[] {
    return this.areas;
  }

  get areasPagina(): Area[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.areasFiltradas.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {
    this.areasService.listar(this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.areas = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar las áreas. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {
    if (!this.filtro.trim()) {
      this.cargar();
      return;
    }

    this.areasService.buscar(this.filtro, this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.areas = respuesta;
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
    if (pagina >= 1) { 
      this.pagina = pagina;
    }
  }

  nueva(): void {
    this.modoEdicion = false;
    this.form = { nombre: '' };
    this.mostrarFormulario = true;
  }

  editar(area: Area): void {
    this.modoEdicion = true;
    this.form = { ...area };
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {
    if (!this.form.nombre?.trim()) {
      this.mostrarMensaje('El nombre del área es obligatorio.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del área?' : '¿Seguro de guardar la nueva área?',
      () => this.guardar()
    );
  }

  private guardar(): void {
    const operacion = this.modoEdicion
      ? this.areasService.modificar((this.form as Area).coda, this.form)
      : this.areasService.registrar(this.form);

    operacion.subscribe({
      next: () => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Área modificada correctamente.' : 'Área registrada correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar el área.', 'error');
      }
    });
  }

  solicitarEliminar(area: Area): void {
    this.pedirConfirmacion(
      `¿Seguro de eliminar el área "${area.nombre}"?`,
      () => this.eliminar(area)
    );
  }

  private eliminar(area: Area): void {
    this.areasService.eliminar(area.coda).subscribe({
      next: () => {
        this.mostrarMensaje('Área dada de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja el área.', 'error');
      }
    });
  }

  solicitarHabilitar(area: Area): void {
    this.pedirConfirmacion(
      `¿Seguro de habilitar el área "${area.nombre}"?`,
      () => this.habilitar(area)
    );
  }

  private habilitar(area: Area): void {
    this.areasService.habilitar(area.coda).subscribe({
      next: () => {
        this.mostrarMensaje('Área habilitada correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar el área.', 'error');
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
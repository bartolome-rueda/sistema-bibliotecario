import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { EditorialesService } from '../../services/editoriales.service';
import { Editorial } from '../../model/editorial.model';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';
type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-gestion-editoriales',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-editoriales.html',
  styleUrl: './gestion-editoriales.css',
})
export class GestionEditoriales implements OnInit {

  private editorialesService = inject(EditorialesService);
  private notificacionesService = inject(NotificacionesService);

  editoriales: Editorial[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<Editorial> = { nombre: '' };

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.editorialesFiltradas.length / this.elementosPorPagina));
  }

  get editorialesFiltradas(): Editorial[] {
    return this.editoriales;
  }

  get editorialesPagina(): Editorial[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.editorialesFiltradas.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {

    this.editorialesService.listar(this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.editoriales = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar las editoriales. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {

    if (!this.filtro.trim()) {
      this.cargar();
      return;
    }

    this.editorialesService.buscar(this.filtro, this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.editoriales = respuesta;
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

  editar(editorial: Editorial): void {
    this.modoEdicion = true;
    this.form = { ...editorial };
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {
    if (!this.form.nombre?.trim()) {
      this.mostrarMensaje('El nombre de la editorial es obligatorio.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos de la editorial?' : '¿Seguro de guardar la nueva editorial?',
      () => this.guardar()
    );
  }

  private guardar(): void {
    const operacion = this.modoEdicion
      ? this.editorialesService.modificar((this.form as Editorial).code, this.form)
      : this.editorialesService.registrar(this.form);

    operacion.subscribe({
      next: () => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Editorial modificada correctamente.' : 'Editorial registrada correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar la editorial.', 'error');
      }
    });
  }

  solicitarEliminar(editorial: Editorial): void {
    this.pedirConfirmacion(
      `¿Seguro de eliminar la editorial "${editorial.nombre}"?`,
      () => this.eliminar(editorial)
    );
  }

  private eliminar(editorial: Editorial): void {
    this.editorialesService.eliminar(editorial.code).subscribe({
      next: () => {
        this.mostrarMensaje('Editorial dada de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja la editorial.', 'error');
      }
    });
  }

  solicitarHabilitar(editorial: Editorial): void {
    this.pedirConfirmacion(
      `¿Seguro de habilitar la editorial "${editorial.nombre}"?`,
      () => this.habilitar(editorial)
    );
  }

  private habilitar(editorial: Editorial): void {
    this.editorialesService.habilitar(editorial.code).subscribe({
      next: () => {
        this.mostrarMensaje('Editorial habilitada correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar la editorial.', 'error');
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

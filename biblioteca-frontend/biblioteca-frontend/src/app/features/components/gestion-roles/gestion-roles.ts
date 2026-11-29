import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { RolesGestionService } from '../../services/roles-gestion.service';
import { RolGestion } from '../../model/seguridad.model';

import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-gestion-roles',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-roles.html',
})
export class GestionRoles implements OnInit {

  private rolesService = inject(RolesGestionService);
  private notificaciones = inject(NotificacionesService);

  roles: RolGestion[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  codrEdicion: number | null = null;
  nombreAnterior = '';
  nombreForm = '';

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.roles.length / this.elementosPorPagina));
  }

  get rolesPagina(): RolGestion[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.roles.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {
    this.rolesService.listar(this.filtro, this.estadoFiltro).subscribe({
      next: (r) => {
        this.roles = r;
        this.pagina = 1;
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudieron cargar los roles. Verifique la conexión con el backend.', 'error');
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

  nuevoRol(): void {
    this.modoEdicion = false;
    this.codrEdicion = null;
    this.nombreAnterior = '';
    this.nombreForm = '';
    this.mostrarFormulario = true;
  }

  editarRol(rol: RolGestion): void {
    this.modoEdicion = true;
    this.codrEdicion = rol.codr;
    this.nombreAnterior = rol.nombre;
    this.nombreForm = rol.nombre;
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {

    if (!this.nombreForm.trim()) {
      this.notificaciones.mostrar('El nombre del rol es obligatorio.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del Rol?' : '¿Seguro de guardar el nuevo Rol?',
      () => this.guardar()
    );
  }

  private guardar(): void {

    const peticion = this.modoEdicion && this.codrEdicion !== null
      ? this.rolesService.modificar(this.codrEdicion, this.nombreForm)
      : this.rolesService.registrar(this.nombreForm);

    peticion.subscribe({
      next: () => {
        this.notificaciones.mostrar(
          this.modoEdicion ? 'Rol modificado correctamente.' : 'Rol registrado correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo guardar el Rol.', 'error');
      }
    });
  }

  solicitarEliminar(rol: RolGestion): void {
    this.pedirConfirmacion('¿Seguro de Eliminar el Rol ?', () => this.eliminar(rol));
  }

  private eliminar(rol: RolGestion): void {
    this.rolesService.eliminar(rol.codr).subscribe({
      next: () => {
        this.notificaciones.mostrar('Rol eliminado correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo eliminar el Rol.', 'error');
      }
    });
  }

  solicitarHabilitar(rol: RolGestion): void {
    this.pedirConfirmacion('¿Seguro de Habilitar el Rol ?', () => this.habilitar(rol));
  }

  private habilitar(rol: RolGestion): void {
    this.rolesService.habilitar(rol.codr).subscribe({
      next: () => {
        this.notificaciones.mostrar('Rol habilitado correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo habilitar el Rol.', 'error');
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

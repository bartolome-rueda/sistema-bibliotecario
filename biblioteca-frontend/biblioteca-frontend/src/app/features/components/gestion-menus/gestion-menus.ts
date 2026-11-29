import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { MenusGestionService } from '../../services/menus-gestion.service';
import { MenuGestion } from '../../model/seguridad.model';

import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-gestion-menus',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-menus.html',
})
export class GestionMenus implements OnInit {

  private menusService = inject(MenusGestionService);
  private notificaciones = inject(NotificacionesService);

  menus: MenuGestion[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  codmEdicion: number | null = null;
  nombreAnterior = '';
  nombreForm = '';
  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.cargar();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.menus.length / this.elementosPorPagina));
  }

  get menusPagina(): MenuGestion[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.menus.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargar(): void {
    this.menusService.listar(this.filtro, this.estadoFiltro).subscribe({
      next: (r) => {
        this.menus = r;
        this.pagina = 1;
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar('No se pudieron cargar los menús. Verifique la conexión con el backend.', 'error');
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

  nuevoMenu(): void {
    this.modoEdicion = false;
    this.codmEdicion = null;
    this.nombreAnterior = '';
    this.nombreForm = '';
    this.mostrarFormulario = true;
  }

  editarMenu(menu: MenuGestion): void {
    this.modoEdicion = true;
    this.codmEdicion = menu.codm;
    this.nombreAnterior = menu.nombre;
    this.nombreForm = menu.nombre;
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {
    if (!this.nombreForm.trim()) {
      this.notificaciones.mostrar('El nombre del menú es obligatorio.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del Menú?' : '¿Seguro de guardar el nuevo Menú?',
      () => this.guardar()
    );
  }

  private guardar(): void {
    const peticion = this.modoEdicion && this.codmEdicion !== null
      ? this.menusService.modificar(this.codmEdicion, this.nombreForm)
      : this.menusService.registrar(this.nombreForm);

    peticion.subscribe({
      next: () => {
        this.notificaciones.mostrar(
          this.modoEdicion ? 'Menú modificado correctamente.' : 'Menú registrado correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo guardar el Menú.', 'error');
      }
    });
  }

  solicitarEliminar(menu: MenuGestion): void {
    this.pedirConfirmacion('¿Seguro de Eliminar el Menú ?', () => this.eliminar(menu));
  }

  private eliminar(menu: MenuGestion): void {
    this.menusService.eliminar(menu.codm).subscribe({
      next: () => {
        this.notificaciones.mostrar('Menú eliminado correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo eliminar el Menú.', 'error');
      }
    });
  }

  solicitarHabilitar(menu: MenuGestion): void {
    this.pedirConfirmacion('¿Seguro de Habilitar el Menú ?', () => this.habilitar(menu));
  }

  private habilitar(menu: MenuGestion): void {
    this.menusService.habilitar(menu.codm).subscribe({
      next: () => {
        this.notificaciones.mostrar('Menú habilitado correctamente.', 'exito');
        this.cargar();
      },
      error: (e) => {
        console.error(e);
        this.notificaciones.mostrar(e?.error?.mensaje ?? 'No se pudo habilitar el Menú.', 'error');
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

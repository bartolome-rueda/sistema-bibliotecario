import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AutoresService } from '../../services/autores.service';
import { Autor } from '../../model/autor.model';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';
import { ImpresionService } from '../../../shared/services/impresion.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-gestion-autores',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-autores.html',
  styleUrl: './gestion-autores.css',
})
export class GestionAutores implements OnInit {

  private autoresService = inject(AutoresService);
  private notificacionesService = inject(NotificacionesService);

  autores: Autor[] = [];
  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<Autor> = this.autorVacio();

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;
  private impresionService = inject(ImpresionService);

  mostrarDetalle = false;
  autorDetalle: Autor | null = null;
  fechaImpresion = '';

  ngOnInit(): void {
    this.cargar();
  }

  private autorVacio(): Partial<Autor> {
    return { nombre: '', ap: '', am: '', genero: '' };
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.autores.length / this.elementosPorPagina));
  }

  get autoresPagina(): Autor[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.autores.slice(inicio, inicio + this.elementosPorPagina);
  }

  nombreCompleto(autor: Autor): string {
    return [autor.nombre, autor.ap, autor.am].filter(Boolean).join(' ');
  }

  generoTexto(genero: string | null): string {
    if (genero === 'M') { return 'Masculino'; }
    if (genero === 'F') { return 'Femenino'; }
    return 'No registrado';
  }

  cargar(): void {
    this.autoresService.listar(this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.autores = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar los autores. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {
    if (!this.filtro.trim()) {
      this.cargar();
      return;
    }

    this.autoresService.buscar(this.filtro, this.estadoFiltro).subscribe({
      next: (respuesta) => {
        this.autores = respuesta;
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

  nuevo(): void {
    this.modoEdicion = false;
    this.form = this.autorVacio();
    this.mostrarFormulario = true;
  }

  editar(autor: Autor): void {
    this.modoEdicion = true;
    this.form = { ...autor };
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {

    if (!this.form.nombre?.trim()) {
      this.mostrarMensaje('El nombre del autor es obligatorio.', 'error');
      return;
    }
    if (!this.form.ap?.trim() && !this.form.am?.trim()) {
      this.mostrarMensaje('Debe ingresar al menos un apellido (paterno o materno).', 'error');
      return;
    }

    if (!this.form.genero) {
      this.mostrarMensaje('Debe seleccionar el género.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del autor?' : '¿Seguro de guardar el nuevo autor?',
      () => this.guardar()
    );
  }

  private guardar(): void {

    const operacion = this.modoEdicion
      ? this.autoresService.modificar((this.form as Autor).coda, this.form)
      : this.autoresService.registrar(this.form);

    operacion.subscribe({
      next: () => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Autor modificado correctamente.' : 'Autor registrado correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar el autor.', 'error');
      }
    });
  }

  solicitarEliminar(autor: Autor): void {
    this.pedirConfirmacion(
      `¿Seguro de eliminar el autor "${this.nombreCompleto(autor)}"?`,
      () => this.eliminar(autor)
    );
  }

  private eliminar(autor: Autor): void {
    this.autoresService.eliminar(autor.coda).subscribe({
      next: () => {
        this.mostrarMensaje('Autor dado de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja el autor.', 'error');
      }
    });
  }

  solicitarHabilitar(autor: Autor): void {
    this.pedirConfirmacion(
      `¿Seguro de habilitar el autor "${this.nombreCompleto(autor)}"?`,
      () => this.habilitar(autor)
    );
  }

  private habilitar(autor: Autor): void {
    this.autoresService.habilitar(autor.coda).subscribe({
      next: () => {
        this.mostrarMensaje('Autor habilitado correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar el autor.', 'error');
      }
    });
  }

  visualizar(autor: Autor): void {
    this.autorDetalle = autor;
    this.fechaImpresion = new Date().toLocaleDateString('es-BO', {
      day: '2-digit',
      month: 'long',
      year: 'numeric'
    });
    this.mostrarDetalle = true;
  }

  cerrarDetalle(): void {
    this.mostrarDetalle = false;
    this.autorDetalle = null;
  }

   imprimirDetalle(): void {
     this.impresionService.imprimirElemento('ficha-autor', 'Ficha del Autor');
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

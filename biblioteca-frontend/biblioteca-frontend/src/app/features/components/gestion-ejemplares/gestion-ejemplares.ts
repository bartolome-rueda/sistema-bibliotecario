import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TextosService } from '../../services/textos.service';
import { EjemplaresService } from '../../services/ejemplares.service';
import { AreasService } from '../../services/areas.service';
import { EditorialesService } from '../../services/editoriales.service';
import { TiposService } from '../../services/tipos.service';

import { Texto } from '../../model/texto.model';
import { Ejemplar } from '../../model/ejemplar.model';
import { Area } from '../../model/area.model';
import { Editorial } from '../../model/editorial.model';
import { Tipo } from '../../model/tipo.model';

import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';
type EstadoEjemplar = 'activos' | 'bajas';

const ELEMENTOS_POR_PAGINA = 10;

@Component({
  selector: 'app-gestion-ejemplares',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-ejemplares.html',
  styleUrl: './gestion-ejemplares.css',
})
export class GestionEjemplares implements OnInit {

  private textosService = inject(TextosService);
  private ejemplaresService = inject(EjemplaresService);
  private areasService = inject(AreasService);
  private editorialesService = inject(EditorialesService);
  private tiposService = inject(TiposService);
  private notificacionesService = inject(NotificacionesService);

  textos: Texto[] = [];
  areas: Area[] = [];
  editoriales: Editorial[] = [];
  tipos: Tipo[] = [];

  filtro = '';
  codaFiltro: number | null = null;
  codeFiltro: number | null = null;
  codtipoFiltro: number | null = null;
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  textoSeleccionado: Texto | null = null;

  ejemplares: Ejemplar[] = [];
  estadoEjemplarFiltro: EstadoEjemplar = 'activos';
  paginaEjemplares = 1;
  mostrarFormulario = false;
  modoEdicion = false;
  nroInventarioAnterior: number | null = null;
  nroInventarioForm = '';
  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;

  ngOnInit(): void {
    this.areasService.listar('activos').subscribe({ next: (r) => (this.areas = r), error: () => {} });
    this.editorialesService.listar('activos').subscribe({ next: (r) => (this.editoriales = r), error: () => {} });
    this.tiposService.listar('activos').subscribe({ next: (r) => (this.tipos = r), error: () => {} });
    this.cargarTextos();
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.textos.length / this.elementosPorPagina));
  }

  get textosPagina(): Texto[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.textos.slice(inicio, inicio + this.elementosPorPagina);
  }

  cargarTextos(): void {

    this.textosService.listar({
      filtro: this.filtro || undefined,
      coda: this.codaFiltro,
      code: this.codeFiltro,
      codtipo: this.codtipoFiltro,
      estado: this.estadoFiltro
    }).subscribe({
      next: (respuesta) => {
        this.textos = respuesta;
        this.pagina = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar los textos. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {
    this.cargarTextos();
  }

  cambiarEstadoFiltro(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.cargarTextos();
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1) {
      this.pagina = pagina;
    }
  }

  seleccionarTexto(texto: Texto): void {
    this.textoSeleccionado = texto;
    this.estadoEjemplarFiltro = 'activos';
    this.cargarEjemplares();
  }

  cambiarEstadoEjemplarFiltro(estado: EstadoEjemplar): void {
    this.estadoEjemplarFiltro = estado;
    this.cargarEjemplares();
  }

  private cargarEjemplares(): void {

    if (!this.textoSeleccionado) {
      this.ejemplares = [];
      return;
    }

    this.ejemplaresService.listarPorTexto(this.textoSeleccionado.codt, this.estadoEjemplarFiltro).subscribe({
      next: (respuesta) => {
        this.ejemplares = respuesta;
        this.paginaEjemplares = 1;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar los ejemplares.', 'error');
      }
    });
  }

  nuevoEjemplar(): void {

    if (!this.textoSeleccionado) {
      this.mostrarMensaje('Seleccione un Texto para poder adicionar Ejemplares.', 'error');
      return;
    }

    this.modoEdicion = false;
    this.nroInventarioForm = '';
    this.mostrarFormulario = true;
  }

  editarEjemplar(ejemplar: Ejemplar): void {
    this.modoEdicion = true;
    this.nroInventarioAnterior = ejemplar.codinv;
    this.nroInventarioForm = String(ejemplar.codinv);
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  solicitarGuardar(): void {

    const nro = this.nroInventarioForm.trim();
    if (!nro) {
      this.mostrarMensaje('El número de inventario es obligatorio.', 'error');
      return;
    }
    if (!/^\d+$/.test(nro) || Number(nro) <= 0 || Number(nro) > 2147483647) {
      this.mostrarMensaje('El número de inventario debe ser un número entero mayor a cero.', 'error');
      return;
    }
    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar el número de inventario?' : '¿Seguro de guardar el nuevo Ejemplar?',
      () => this.guardar()
    );
  }

  private guardar(): void {

    if (this.modoEdicion && this.nroInventarioAnterior !== null) {
      this.ejemplaresService.modificar(this.nroInventarioAnterior, Number(this.nroInventarioForm)).subscribe({
        next: () => {
          this.mostrarMensaje('Ejemplar modificado correctamente.', 'exito');
          this.mostrarFormulario = false;
          this.cargarEjemplares();
        },
        error: (error) => {
          console.error(error);
          this.mostrarMensaje(this.textoError(error, 'No se pudo modificar el Ejemplar (verifique que el número no esté repetido).'), 'error');
        }
      });

    } else if (this.textoSeleccionado) {

      this.ejemplaresService.registrar({
        codinv: Number(this.nroInventarioForm),
        codt: this.textoSeleccionado.codt,
        disponible: 1,
        estado: 1
      }).subscribe({
        next: () => {
          this.mostrarMensaje('Ejemplar registrado correctamente.', 'exito');
          this.mostrarFormulario = false;
          this.cargarEjemplares();
        },
        error: (error) => {
          console.error(error);
          this.mostrarMensaje(this.textoError(error, 'No se pudo registrar el Ejemplar.'), 'error');
        }
      });
    }
  }

  solicitarEliminar(ejemplar: Ejemplar): void {
    this.pedirConfirmacion(
      '¿Seguro de Eliminar el Ejemplar ?',
      () => this.eliminar(ejemplar)
    );
  }

  private eliminar(ejemplar: Ejemplar): void {
    this.ejemplaresService.eliminar(ejemplar.codinv).subscribe({
      next: () => {
        this.mostrarMensaje('Ejemplar eliminado correctamente.', 'exito');
        this.cargarEjemplares();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(this.textoError(error, 'No se pudo eliminar el Ejemplar.'), 'error');
      }
    });
  }

  solicitarHabilitar(ejemplar: Ejemplar): void {
    this.pedirConfirmacion(
      '¿Seguro de Habilitar el Ejemplar ?',
      () => this.habilitar(ejemplar)
    );
  }

  private habilitar(ejemplar: Ejemplar): void {
    this.ejemplaresService.habilitar(ejemplar.codinv).subscribe({
      next: () => {
        this.mostrarMensaje('Ejemplar habilitado correctamente.', 'exito');
        this.cargarEjemplares();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(this.textoError(error, 'No se pudo habilitar el Ejemplar.'), 'error');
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
  
  private textoError(error: any, porDefecto: string): string {
    return typeof error?.error === 'string' && error.error.trim() ? error.error : porDefecto;
  }

   private mostrarMensaje(texto: string, tipo: 'exito' | 'error'): void {
     this.notificacionesService.mostrar(texto, tipo);
   }
}
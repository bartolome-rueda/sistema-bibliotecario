import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TextosService } from '../../services/textos.service';
import { AreasService } from '../../services/areas.service';
import { EditorialesService } from '../../services/editoriales.service';
import { TiposService } from '../../services/tipos.service';
import { AutoresService } from '../../services/autores.service';

import { Texto, TextoAutor } from '../../model/texto.model';
import { Area } from '../../model/area.model';
import { Editorial } from '../../model/editorial.model';
import { Tipo } from '../../model/tipo.model';
import { Autor } from '../../model/autor.model';

import { Paginador } from '../../../shared/components/paginador/paginador';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';
import { ImpresionService } from '../../../shared/services/impresion.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

const ELEMENTOS_POR_PAGINA = 15;

@Component({
  selector: 'app-gestion-textos',
  imports: [FormsModule, DialogoConfirmacion, Paginador],
  templateUrl: './gestion-textos.html',
  styleUrl: './gestion-textos.css',
})
export class GestionTextos implements OnInit {

  private textosService = inject(TextosService);
  private areasService = inject(AreasService);
  private editorialesService = inject(EditorialesService);
  private tiposService = inject(TiposService);
  private autoresService = inject(AutoresService);
  private notificacionesService = inject(NotificacionesService);
  private impresionService = inject(ImpresionService);

  textos: Texto[] = [];

  areas: Area[] = [];
  editoriales: Editorial[] = [];
  tipos: Tipo[] = [];
  autoresDisponibles: Autor[] = [];

  filtro = '';
  codaFiltro: number | null = null;
  codeFiltro: number | null = null;
  codtipoFiltro: number | null = null;
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<Texto> = this.textoVacio();
  archivoDocumento: File | null = null;

  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;
  mostrarDetalle = false;
  textoDetalle: Texto | null = null;

  ngOnInit(): void {
    this.areasService.listar('activos').subscribe({ next: (r) => (this.areas = r), error: () => {} });
    this.editorialesService.listar('activos').subscribe({ next: (r) => (this.editoriales = r), error: () => {} });
    this.tiposService.listar('activos').subscribe({ next: (r) => (this.tipos = r), error: () => {} });
    this.autoresService.listar('activos').subscribe({ next: (r) => (this.autoresDisponibles = r), error: () => {} });
    this.cargar();
  }

  private textoVacio(): Partial<Texto> {
    return {
      titulo: '',
      isbn: '',
      edicion: null,
      fechaPub: '',
      coda: undefined,
      code: undefined,
      tipoTexto: 'I',
      codtipo: null,
      documento: '',
      resumen: '',
      autores: []
    };
  }

  get totalPaginas(): number {
    return Math.max(1, Math.ceil(this.textos.length / this.elementosPorPagina));
  }

  get textosPagina(): Texto[] {
    const inicio = (this.pagina - 1) * this.elementosPorPagina;
    return this.textos.slice(inicio, inicio + this.elementosPorPagina);
  }

  get tipoRequiereDocumento(): boolean {
    const tipo = this.tipos.find((t) => t.codtipo === this.form.codtipo);
    return !!tipo && tipo.sw === 1;
  }

  cargar(): void {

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
    this.cargar();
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

  // ---------- B-10.1 Adicionar ----------
    nuevo(): void {
    this.modoEdicion = false;
    this.form = this.textoVacio();
    this.archivoDocumento = null;
    this.mostrarFormulario = true;
  }

  // ---------- B-10.2 Modificar ----------

    editar(texto: Texto): void {
      this.modoEdicion = true;
      this.form = { ...texto, autores: texto.autores ? [...texto.autores] : [] };
      this.archivoDocumento = null;
      this.mostrarFormulario = true;
    }

    cancelarFormulario(): void {
      this.archivoDocumento = null;
      this.mostrarFormulario = false;
    }

  seleccionarTipo(tipo: Tipo): void {
    this.form.codtipo = tipo.codtipo;
    this.form.tipoTexto = tipo.sw === 1 ? 'D' : 'I';
    if (tipo.sw !== 1) {
      this.archivoDocumento = null;
      this.form.documento = '';
    }
  }

  agregarAutor(): void {
    this.form.autores = [...(this.form.autores ?? []), { coda: 0 } as TextoAutor];
  }

  quitarAutor(indice: number): void {
    this.form.autores = (this.form.autores ?? []).filter((_, i) => i !== indice);
  }
    archivoSeleccionado(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    this.archivoDocumento = input.files && input.files.length > 0 ? input.files[0] : null;
  }

  solicitarGuardar(): void {

    if (!this.form.titulo?.trim()) {
      this.mostrarMensaje('El título del texto es obligatorio.', 'error');
      return;
    }
    //nuevo
    if (!this.form.isbn?.trim()) {
      this.mostrarMensaje('El ISBN del texto es obligatorio.', 'error');
      return;
    }

    if (!/^[0-9A-Za-z-]+$/.test(this.form.isbn.trim())) {
      this.mostrarMensaje('El ISBN solo puede contener letras, números y guiones.', 'error');
      return;
    }
    if (this.form.edicion != null && String(this.form.edicion) !== '' &&
        (!Number.isInteger(Number(this.form.edicion)) || Number(this.form.edicion) <= 0)) {
      this.mostrarMensaje('La edición debe ser un número entero mayor a cero.', 'error');
      return;
    }
    if (this.form.fechaPub && this.form.fechaPub > new Date().toISOString().slice(0, 10)) {
      this.mostrarMensaje('La fecha de publicación no puede ser futura.', 'error');
      return;
    }

    if (!this.form.coda || !this.form.code) {
      this.mostrarMensaje('Debe seleccionar el Área y la Editorial.', 'error');
      return;
    }

    if (!this.form.codtipo) {
      this.mostrarMensaje('Seleccione el Tipo del texto.', 'error');
      return;
    }

    if (this.tipoRequiereDocumento && !this.archivoDocumento && !this.form.documento) {
      this.mostrarMensaje('Este tipo requiere subir un Documento Digital.', 'error');
      return;
    }

    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos del texto?' : '¿Seguro de guardar el nuevo texto?',
      () => this.guardar()
    );
  }

private guardar(): void {

  const operacion = this.modoEdicion
    ? this.textosService.modificar((this.form as Texto).codt, this.form)
    : this.textosService.registrar(this.form);

  operacion.subscribe({
    next: (texto) => {
      const codt = texto?.codt ?? (this.form as Texto).codt;

      this.subirDocumentoSiCorresponde(codt, () => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Texto modificado correctamente.' : 'Texto registrado correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.cargar();
      });
    },
    error: (error) => {
      console.error(error);
      this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar el texto.', 'error');
    }
  });
}

private subirDocumentoSiCorresponde(codt: number, alTerminar: () => void): void {

  if (!this.archivoDocumento || !this.tipoRequiereDocumento || !this.form.codtipo) {
    alTerminar();
    return;
  }

  this.textosService.subirDocumento(codt, this.form.codtipo, this.archivoDocumento).subscribe({
    next: () => alTerminar(),
    error: (error) => {
      console.error(error);
      const motivo = typeof error?.error === 'string' && error.error.trim()
        ? error.error
        : 'verifique que sea PDF, DOC, DOCX o EPUB';
      this.mostrarMensaje(`El texto se guardó, pero no se pudo subir el documento: ${motivo}`, 'error');
      this.mostrarFormulario = false;
      this.cargar();
    }
  });
}

  solicitarEliminar(texto: Texto): void {
    this.pedirConfirmacion(
      '¿Seguro de Eliminar Datos del Texto ?',
      () => this.eliminar(texto)
    );
  }

  private eliminar(texto: Texto): void {
    this.textosService.eliminar(texto.codt).subscribe({
      next: () => {
        this.mostrarMensaje('Texto dado de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja el texto.', 'error');
      }
    });
  }

  solicitarHabilitar(texto: Texto): void {
    this.pedirConfirmacion(
      '¿Seguro de Habilitar el Texto ?',
      () => this.habilitar(texto)
    );
  }

  private habilitar(texto: Texto): void {
    this.textosService.habilitar(texto.codt).subscribe({
      next: () => {
        this.mostrarMensaje('Texto habilitado correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar el texto.', 'error');
      }
    });
  }

  visualizar(texto: Texto): void {
    this.textoDetalle = texto;
    this.mostrarDetalle = true;
  }

  cerrarDetalle(): void {
    this.mostrarDetalle = false;
    this.textoDetalle = null;
  }

  imprimirDetalle(): void {
    this.impresionService.imprimirElemento('ficha-texto', 'Ficha del Texto');
  }

  nombreArea(coda: number | null | undefined): string {
    return this.areas.find((a) => a.coda === coda)?.nombre ?? '';
  }

  nombreEditorial(code: number | null | undefined): string {
    return this.editoriales.find((e) => e.code === code)?.nombre ?? '';
  }

  nombreTipo(codtipo: number | null | undefined): string {
    return this.tipos.find((t) => t.codtipo === codtipo)?.nombre ?? '';
  }
    nombreAutor(coda: number): string {
    const autor = this.autoresDisponibles.find((a) => a.coda === coda);
    return autor ? [autor.nombre, autor.ap, autor.am].filter(Boolean).join(' ') : '';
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

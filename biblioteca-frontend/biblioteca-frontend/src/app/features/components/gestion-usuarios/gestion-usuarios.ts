import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GestionUsuariosService } from '../../services/gestion-usuarios.service';
import { PersonaGestion } from '../../model/persona-gestion.model';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';
import { PersonaDetalle } from '../../model/persona-detalle.model';
import { FotosService } from '../../services/fotos.service';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';
import { Paginador } from '../../../shared/components/paginador/paginador';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';
type TipoPersonalFiltro = '' | 'A' | 'P';

const ELEMENTOS_POR_PAGINA = 15;
const FOTO_POR_DEFECTO = '/img/UserB.png';

@Component({
  selector: 'app-gestion-usuarios',
  imports: [FormsModule, DialogoConfirmacion, Paginador ],
  templateUrl: './gestion-usuarios.html',
  styleUrl: './gestion-usuarios.css',
})
export class GestionUsuarios implements OnInit {

  private gestionUsuariosService = inject(GestionUsuariosService);
  private fotosService = inject(FotosService);
  private notificacionesService = inject(NotificacionesService);

  readonly fotoPorDefecto = FOTO_POR_DEFECTO;

  usuarios: PersonaGestion[] = [];

  filtro = '';
  tipoPersonalFiltro: TipoPersonalFiltro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  pagina = 1;
  readonly elementosPorPagina = ELEMENTOS_POR_PAGINA;
  totalPaginas = 1;

  mostrarFormulario = false;
  modoEdicion = false;
  form: Partial<PersonaGestion> = this.personaVacia();

  archivoFotoSeleccionado: File | null = null;
  mostrarAcceso = false;
  modoAccesoEdicion = false;
  accesoPersona: PersonaGestion | null = null;
  accesoLogin = '';
  accesoPassword = '';
  accesoRepetirPassword = '';
  mostrarConfirmacion = false;
  mensajeConfirmacion = '';
  private accionConfirmada: (() => void) | null = null;
  mostrarDetalle = false;
  personaDetalle: PersonaDetalle | null = null;
  cargandoDetalle = false;

  ngOnInit(): void {
    this.cargar();
  }

  private personaVacia(): Partial<PersonaGestion> {
    return {
      nombre: '',
      ap: '',
      am: '',
      genero: '',
      tipoper: '',
      foto: null,
      ci: '',
      telefonos: ['']
    };
  }

  nombreCompleto(persona: {
    nombre: string;
    ap: string | null;
    am: string | null;
  }): string {
    return [persona.nombre, persona.ap, persona.am]
      .filter(Boolean)
      .join(' ');
  }

 urlFoto(entidad: { foto: string | null | undefined }): string {
  return this.fotosService.urlFoto(entidad.foto) ?? this.fotoPorDefecto;
}

  cargar(): void {

    this.gestionUsuariosService.listar({
      filtro: this.filtro || undefined,
      tipoper: this.tipoPersonalFiltro || undefined,
      estado: this.estadoFiltro,
      pagina: this.pagina
    }).subscribe({
        next: (respuesta) => {
        this.usuarios = respuesta.contenido;
        this.totalPaginas = respuesta.totalPaginas;
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('No se pudieron cargar los usuarios. Verifique la conexión con el backend.', 'error');
      }
    });
  }

  buscar(): void {
    this.pagina = 1;
    this.cargar();
  }

  cambiarEstadoFiltro(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.pagina = 1;
    this.cargar();
  }

  cambiarTipoPersonalFiltro(): void {
    this.pagina = 1;
    this.cargar();
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1) {
      this.pagina = pagina;
      this.cargar();
    }
  }

  nuevo(): void {
    this.modoEdicion = false;
    this.form = this.personaVacia();
    this.archivoFotoSeleccionado = null;
    this.mostrarFormulario = true;
  }

  editar(persona: PersonaGestion): void {
    this.modoEdicion = true;
    this.form = { ...persona, telefonos: [...persona.telefonos] };
    this.archivoFotoSeleccionado = null;
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
  }

  agregarTelefono(): void {
    this.form.telefonos = [...(this.form.telefonos ?? []), ''];
  }

  quitarTelefono(indice: number): void {
    this.form.telefonos = (this.form.telefonos ?? []).filter((_, i) => i !== indice);
  }

  seleccionarFotoPersona(event: Event): void {

    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.archivoFotoSeleccionado = input.files[0];
    }
  }

  solicitarGuardar(): void {

    if (!this.form.nombre?.trim()) {
      this.mostrarMensaje('El nombre es obligatorio.', 'error');
      return;
    }

    if (!this.form.ap?.trim() && !this.form.am?.trim()) {
      this.mostrarMensaje('Debe ingresar al menos un apellido (paterno o materno).', 'error');
      return;
    }
    if (!this.form.genero) {
      this.mostrarMensaje('Debe seleccionar el Género.', 'error');
      return;
    }

    if (!this.form.tipoper) {
      this.mostrarMensaje('Debe seleccionar el Tipo Personal.', 'error');
      return;
    }

    const hayTelefono = (this.form.telefonos ?? []).some(t => t?.trim());
    if (!hayTelefono) {
      this.mostrarMensaje('Debe ingresar al menos un teléfono.', 'error');
      return;
    }
    this.pedirConfirmacion(
      this.modoEdicion ? '¿Seguro de modificar los datos de la persona?' : '¿Seguro de guardar los datos de la nueva persona?',
      () => this.guardar()
    );
  }

  private guardar(): void {

    const operacion = this.modoEdicion
      ? this.gestionUsuariosService.modificar((this.form as PersonaGestion).codper, this.form)
      : this.gestionUsuariosService.registrar(this.form);

    operacion.subscribe({
      next: (persona) => {
        this.mostrarMensaje(
          this.modoEdicion ? 'Datos modificados correctamente.' : 'Persona registrada correctamente.',
          'exito'
        );
        this.mostrarFormulario = false;
        this.subirFotoSiCorresponde(persona.codper);
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo guardar la información.', 'error');
      }
    });
  }

  private subirFotoSiCorresponde(codper: number): void {
    if (!this.archivoFotoSeleccionado) {
      return;
    }

    this.fotosService.subir(codper, this.archivoFotoSeleccionado).subscribe({
      next: () => {
        this.archivoFotoSeleccionado = null;
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje('Los datos se guardaron, pero no se pudo subir la foto.', 'error');
      }
    });
  }

  solicitarEliminar(persona: PersonaGestion): void {
    this.pedirConfirmacion(
      '¿Seguro de Eliminar Datos de la Persona ?',
      () => this.eliminar(persona)
    );
  }

  private eliminar(persona: PersonaGestion): void {
    this.gestionUsuariosService.eliminar(persona.codper).subscribe({
      next: () => {
        this.mostrarMensaje('Persona dada de baja correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo dar de baja a la persona.', 'error');
      }
    });
  }

  solicitarHabilitar(persona: PersonaGestion): void {
    this.pedirConfirmacion(
      '¿Seguro de Habilitar a la Persona ?',
      () => this.habilitar(persona)
    );
  }

  private habilitar(persona: PersonaGestion): void {
    this.gestionUsuariosService.habilitar(persona.codper).subscribe({
      next: () => {
        this.mostrarMensaje('Persona habilitada correctamente.', 'exito');
        this.cargar();
      },
      error: (error) => {
        console.error(error);
        this.mostrarMensaje(error?.error?.mensaje ?? 'No se pudo habilitar a la persona.', 'error');
      }
    });
  }

  asignarAcceso(persona: PersonaGestion): void {
    this.modoAccesoEdicion = false;
    this.accesoPersona = persona;
    this.accesoLogin = '';
    this.accesoPassword = '';
    this.accesoRepetirPassword = '';
    this.mostrarAcceso = true;
  }

  modificarAcceso(persona: PersonaGestion): void {
    this.modoAccesoEdicion = true;
    this.accesoPersona = persona;
    this.accesoLogin = persona.login ?? '';
    this.accesoPassword = '';
    this.accesoRepetirPassword = '';
    this.mostrarAcceso = true;
  }

  cancelarAcceso(): void {
    this.mostrarAcceso = false;
    this.accesoPersona = null;
  }

  solicitarGuardarAcceso(): void {

    if (!this.modoAccesoEdicion && !this.accesoLogin.trim()) {
      this.mostrarMensaje('El nombre de usuario es obligatorio.', 'error');
      return;
    }

    if (!this.accesoPassword.trim()) {
      this.mostrarMensaje('El password es obligatorio.', 'error');
      return;
    }

    if (this.accesoPassword !== this.accesoRepetirPassword) {
      this.mostrarMensaje('El password y su repetición no coinciden.', 'error');
      return;
    }

    this.pedirConfirmacion(
      '¿Confirma guardar los datos de acceso?',
      () => this.guardarAcceso()
    );
  }

  private guardarAcceso(): void {

    if (!this.accesoPersona) {
      return;
    }

    const operacion = this.modoAccesoEdicion
      ? this.gestionUsuariosService.modificarAcceso(this.accesoPersona.codper, this.accesoPassword)
      : this.gestionUsuariosService.asignarAcceso({
          codper: this.accesoPersona.codper,
          login: this.accesoLogin,
          password: this.accesoPassword
        });

    operacion.subscribe({
      next: () => {
        this.mostrarMensaje('Datos de acceso guardados correctamente.', 'exito');
        this.mostrarAcceso = false;
        this.cargar();
      },
        error: (error) => {
        console.error(error);
        this.mostrarMensaje(
          error?.error?.mensaje ?? 'No se pudieron guardar los datos de acceso.',
          'error'
        );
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

  visualizar(persona: PersonaGestion): void {

    this.cargandoDetalle = true;
    this.mostrarDetalle = true;
    this.personaDetalle = null;

    this.gestionUsuariosService.obtenerDetalle(persona.codper).subscribe({
      next: (detalle) => {

        this.personaDetalle = detalle;
        this.cargandoDetalle = false;
      },
      error: (error) => {
        console.error('ERROR DETALLE:', error);

        this.cargandoDetalle = false;
        this.mostrarDetalle = false;

        this.mostrarMensaje(
          'No se pudieron cargar los datos completos de la persona.',
          'error'
        );
      }
    });
  }

  cerrarDetalle(): void {
    this.mostrarDetalle = false;
    this.personaDetalle = null;
  }

  imprimirDetalle(): void {
    window.print();
  }
}
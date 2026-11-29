import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { addIcons } from 'ionicons';
import {
  AlertController, IonContent, IonIcon, IonLabel, IonModal, IonRefresher, IonRefresherContent,
  IonSegment, IonSegmentButton, IonSkeletonText, IonSpinner,
} from '@ionic/angular';
import {
  logOutOutline, bookOutline, calendarOutline, personOutline, homeOutline, businessOutline,
  checkmarkCircle, timeOutline, alertCircle, closeCircle, chevronForward, libraryOutline,
  personCircleOutline, refreshOutline, closeOutline, documentTextOutline,
} from 'ionicons/icons';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../core/auth.service';
import { fechaCorta, textoVencimiento } from '../../shared/fechas';
import { EstadoPrestamo, Prestamo, PrestamoDetalle } from './prestamos.model';
import { PrestamosService } from './prestamos.service';

type Filtro = 'todos' | 'pendientes' | 'entregados';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [
    CommonModule, IonContent, IonIcon, IonLabel, IonModal, IonRefresher, IonRefresherContent,
    IonSegment, IonSegmentButton, IonSkeletonText, IonSpinner,
  ],
  templateUrl: './prestamos.page.html',
  styleUrls: ['./prestamos.page.scss'],
})
export class PrestamosPage implements OnInit {
  private auth = inject(AuthService);
  private servicio = inject(PrestamosService);
  private alertas = inject(AlertController);
  private cdr = inject(ChangeDetectorRef);

  nombre = this.auth.nombre;
  fotoUrl: string | null = null;
  fotoFallo = false; 
  prestamos: Prestamo[] = [];
  cargando = true;
  error = '';
  filtro: Filtro = 'todos';
  modalAbierto = false;
  cargandoDetalle = false;
  errorDetalle = '';
  detalle: PrestamoDetalle | null = null;

  readonly esqueleto = [1, 2, 3];
  readonly fechaCorta = fechaCorta;
  readonly textoVencimiento = textoVencimiento;

  constructor() {
    addIcons({
      logOutOutline, bookOutline, calendarOutline, personOutline, homeOutline, businessOutline,
      checkmarkCircle, timeOutline, alertCircle, closeCircle, chevronForward, libraryOutline,
      personCircleOutline, refreshOutline, closeOutline, documentTextOutline,
    });
  }

  ngOnInit(): void {
    this.cargarPerfil();
    this.cargar();
  }

  private cargarPerfil(): void {
    this.servicio.perfil().subscribe({
      next: (p) => {
        if (p.nombre?.trim()) { this.nombre = p.nombre.trim(); }
        this.fotoUrl = p.foto ? `${environment.apiUrl}/uploads/fotos/${p.foto}` : null;
        this.cdr.markForCheck();
      },
      error: () => { /* si falla se queda con las iniciales y el nombre guardado al ingresar */ },
    });
  }

  cargar(evento?: any): void {
    this.error = '';
    if (!evento) { this.cargando = true; }

    this.servicio.listar().subscribe({
      next: (lista) => {
        this.prestamos = lista;
        this.cargando = false;
        evento?.target.complete();
        this.cdr.markForCheck();
      },
      error: (e) => {
        this.cargando = false;
        evento?.target.complete();
        if (e.status === 0) {
          this.error = 'No se pudo conectar con el servidor. Desliza hacia abajo para reintentar.';
        } else if (e.status !== 401) {
          this.error = 'No se pudieron cargar tus préstamos.';
        }
        this.cdr.markForCheck();
      },
    });
  }

  get iniciales(): string {
    const p = this.nombre.trim().split(/\s+/);
    return ((p[0]?.[0] ?? '') + (p[1]?.[0] ?? '')).toUpperCase() || 'U';
  }
  get primerNombre(): string {
    return this.nombre.trim().split(/\s+/)[0] ?? '';
  }

  get total(): number { return this.prestamos.length; }
  get pendientes(): number {
    return this.prestamos.filter((p) => p.estado === 'PENDIENTE' || p.estado === 'VENCIDO').length;
  }
  get entregados(): number {
    return this.prestamos.filter((p) => p.estado === 'ENTREGADO').length;
  }

  get visibles(): Prestamo[] {
    switch (this.filtro) {
      case 'pendientes': return this.prestamos.filter((p) => p.estado === 'PENDIENTE' || p.estado === 'VENCIDO');
      case 'entregados': return this.prestamos.filter((p) => p.estado === 'ENTREGADO');
      default: return this.prestamos;
    }
  }

  cambiarFiltro(evento: any): void {
    this.filtro = evento.detail.value as Filtro;
  }

  // -------------------------------------------------------------- detalle

  abrirDetalle(p: Prestamo): void {
    this.detalle = null;
    this.errorDetalle = '';
    this.cargandoDetalle = true;
    this.modalAbierto = true;

    this.servicio.detalle(p.codp).subscribe({
      next: (d) => { this.detalle = d; this.cargandoDetalle = false; this.cdr.markForCheck(); },
      error: () => {
        this.cargandoDetalle = false;
        this.errorDetalle = 'No se pudo cargar el detalle del préstamo.';
        this.cdr.markForCheck();
      },
    });
  }

  cerrarDetalle(): void {
    this.modalAbierto = false;
  }

  etiqueta(estado: EstadoPrestamo): string {
    return { PENDIENTE: 'Pendiente', VENCIDO: 'Vencido', ENTREGADO: 'Entregado', ANULADO: 'Anulado' }[estado];
  }

  icono(estado: EstadoPrestamo): string {
    return {
      PENDIENTE: 'time-outline',
      VENCIDO: 'alert-circle',
      ENTREGADO: 'checkmark-circle',
      ANULADO: 'close-circle',
    }[estado];
  }

  resumenLibros(p: Prestamo): string {
    if (!p.primerTitulo) { return 'Sin libros'; }
    const otros = p.totalLibros - 1;
    return otros > 0 ? `${p.primerTitulo}  +${otros} más` : p.primerTitulo;
  }

  async confirmarSalir(): Promise<void> {
      const alerta = await this.alertas.create({
      header: 'Cerrar sesión',
      message: '¿Seguro que quieres salir de tu cuenta?',
      cssClass: 'alerta-bib',
      buttons: [
        { text: 'Cancelar', role: 'cancel', cssClass: 'alerta-cancelar' },
        { text: 'Cerrar sesión', role: 'confirm', cssClass: 'alerta-confirmar', handler: () => this.auth.cerrarSesion() },
      ],
    });
    await alerta.present();
  }
}

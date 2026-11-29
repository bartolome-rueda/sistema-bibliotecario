import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { addIcons } from 'ionicons';
import { eyeOutline, eyeOffOutline, lockClosedOutline, personOutline, alertCircleOutline } from 'ionicons/icons';
import { AuthService } from '../../core/auth.service';
import { IonButton, IonContent, IonIcon, IonInput, IonSpinner } from '@ionic/angular';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, IonContent, IonInput, IonIcon, IonButton, IonSpinner],
  templateUrl: './login.page.html',
  styleUrls: ['./login.page.scss'],
})
export class LoginPage {
  private auth = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  login = '';
  password = '';
  verPassword = false;
  cargando = false;
  mensaje = '';

  constructor() {
    addIcons({ eyeOutline, eyeOffOutline, lockClosedOutline, personOutline, alertCircleOutline });
    if (this.auth.avisoLogin) {
      this.mensaje = this.auth.avisoLogin;
      this.auth.avisoLogin = null;
    }
  }

  entrar(): void {
    if (this.cargando) { return; }

    if (!this.login.trim() || !this.password.trim()) {
      this.mensaje = 'Ingresa tu login y tu password.';
      return;
    }

    this.mensaje = '';
    this.cargando = true;

    this.auth.login(this.login.trim(), this.password).subscribe({
      next: () => {
        this.cargando = false;
        this.password = '';
        this.router.navigateByUrl('/prestamos', { replaceUrl: true });
      },
      error: (error) => {
        this.cargando = false;
        if (error.status === 0) {
          this.mensaje = 'No se pudo conectar con el servidor. Revisa tu conexión.';
        } else if (error.status === 401 && typeof error.error === 'string' && error.error.trim()) {
          this.mensaje = error.error;
        } else if (error.status === 400 || error.status === 401) {
          this.mensaje = error.error?.mensaje
            || (typeof error.error === 'string' && error.error.trim())
            || 'Login o password incorrectos.';
        } else {
          this.mensaje = `Error del servidor (${error.status}). Intenta más tarde.`;
        }
        this.cdr.markForCheck();
      },
    });
  }
}

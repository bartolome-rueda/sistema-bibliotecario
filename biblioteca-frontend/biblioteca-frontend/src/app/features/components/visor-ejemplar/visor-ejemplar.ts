import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';

import { BusquedaPublicaService } from '../../services/busqueda-publica.service';
import { EjemplarDigital } from '../../model/busqueda-publica.model';

@Component({
  selector: 'app-visor-ejemplar',
  imports: [RouterLink],
  templateUrl: './visor-ejemplar.html',
  styleUrl: './visor-ejemplar.css',
})
export class VisorEjemplar implements OnInit {

  private ruta = inject(ActivatedRoute);
  private servicio = inject(BusquedaPublicaService);
  private sanitizer = inject(DomSanitizer);

  ejemplar: EjemplarDigital | null = null;
  urlSegura: SafeResourceUrl | null = null;
  esPdf = false;
  cargando = true;
  noEncontrado = false;

  ngOnInit(): void {
    const codt = Number(this.ruta.snapshot.paramMap.get('codt'));
    const codtipo = Number(this.ruta.snapshot.paramMap.get('codtipo'));

    this.servicio.obtener(codt, codtipo).subscribe({
      next: e => {
        this.ejemplar = e;
        this.esPdf = e.documento.toLowerCase().endsWith('.pdf');
        if (this.esPdf) {
          const url = this.servicio.urlDocumento(e.documento) + '#toolbar=0&navpanes=0';
          this.urlSegura = this.sanitizer.bypassSecurityTrustResourceUrl(url);
        }
        this.cargando = false;
      },
      error: () => {
        this.noEncontrado = true;
        this.cargando = false;
      },
    });
  }
}

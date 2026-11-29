import { Component, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BusquedaPublica } from '../busqueda-publica/busqueda-publica';

@Component({
  selector: 'app-portada',
  imports: [FormsModule, BusquedaPublica],
  templateUrl: './portada.html',
  styleUrl: './portada.css',
})
export class Portada {
  private busqueda = viewChild(BusquedaPublica);
  titulo = '';

  readonly caracteristicas = [
    {
      icono: 'bi-search',
      titulo: 'Búsqueda inteligente',
      texto: 'Encuentra textos por título, autor, área, editorial o tipo de material en segundos.'
    },
    {
      icono: 'bi-file-earmark-richtext',
      titulo: 'Lectura digital',
      texto: 'Abre los ejemplares digitales directamente desde el navegador, sin instalar nada.'
    },
    {
      icono: 'bi-arrow-left-right',
      titulo: 'Préstamos y devoluciones',
      texto: 'El personal controla préstamos, devoluciones e inventario de ejemplares en un solo lugar.'
    },
    {
      icono: 'bi-shield-lock',
      titulo: 'Acceso seguro',
      texto: 'Cada persona ve únicamente las opciones que corresponden a su rol dentro del sistema.'
    }
  ];

  readonly pasos = [
    { numero: 1, titulo: 'Busca', texto: 'Escribe el título o el autor que necesitas.' },
    { numero: 2, titulo: 'Explora', texto: 'Filtra por área, editorial o tipo de material.' },
    { numero: 3, titulo: 'Lee', texto: 'Abre el ejemplar digital en línea.' }
  ];

  buscar(seccion: HTMLElement): void {
    const b = this.busqueda();
    const titulo = this.titulo.trim();

    if (b && titulo) {
      b.titulo = titulo;
      b.buscar();
    }
    this.irA(seccion);
  }

  irA(elemento: HTMLElement): void {
    elemento.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}

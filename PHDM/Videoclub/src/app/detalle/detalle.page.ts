
import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';

import {
  IonContent,
  IonHeader,
  IonTitle,
  IonToolbar,
  IonBackButton,
  IonCard,
  IonCardHeader,
  IonCardTitle,
  IonCardContent,
  IonImg,
  IonButtons
} from '@ionic/angular';

interface Pelicula {
  title: string;
  year: string;
  director: string;
  poster: string;
  synopsis: string;
}

@Component({
  selector: 'app-detalle',
  templateUrl: './detalle.page.html',
  styleUrls: ['./detalle.page.scss'],
  imports: [
    IonContent,
    IonHeader,
    IonTitle,
    IonToolbar,
    IonBackButton,
    IonCard,
    IonCardHeader,
    IonCardTitle,
    IonCardContent,
    IonImg,
    IonButtons
  ],
})
export class DetallePage implements OnInit {

  private activatedRoute = inject(ActivatedRoute);
  private http = inject(HttpClient);

  pelicula = signal<Pelicula | null>(null);

  ngOnInit() {
    const id = Number(this.activatedRoute.snapshot.paramMap.get('id'));

    this.http.get<Pelicula[]>('assets/lista_peliculas.json').subscribe({
      next: (datos) => {
        this.pelicula.set(datos[id - 1]);
        console.log('ID recibido:', id);
        console.log('Película seleccionada:', this.pelicula());
      },
      error: (error) => {
        console.error('Error cargando películas:', error);
      }
    });
  }
}
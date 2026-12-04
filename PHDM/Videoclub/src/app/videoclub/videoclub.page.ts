import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import {IonHeader, IonToolbar, IonTitle, IonContent, IonList, IonItem, IonThumbnail, IonImg, IonLabel, IonButtons, IonBackButton } from '@ionic/angular';

// Estructura de una película
interface Pelicula {
  title: string;
  year: string;
  director: string;
  poster: string;
  synopsis: string;
}

@Component({
  selector: 'app-videoclub',
  templateUrl: './videoclub.page.html',
  styleUrls: ['./videoclub.page.scss'],
  imports: [IonHeader, IonToolbar, IonTitle, IonContent, IonList, IonItem, IonThumbnail, IonImg, IonLabel, IonButtons, IonBackButton]
})
export class VideoclubPage implements OnInit {
  private router = inject(Router);

  private http = inject(HttpClient);

  // Con signal, Angular repinta la vista cuando cambia el valor
  peliculas = signal<Pelicula[]>([]);

  ngOnInit() {
    this.http.get<Pelicula[]>('assets/lista_peliculas.json')
      .subscribe({
        next: (datos) => {
          this.peliculas.set(datos);
          console.log('Películas cargadas:', datos);
        },
        error: (error) => {
          console.error('Error cargando películas:', error);
        }
      });
  }

  verPaginaDetalle(id: number): void {
    this.router.navigate(['/detalle', id]);
  }

  ionViewWillEnter() {
    console.log('ionViewWillEnter VideoclubPage');
  }

  ionViewDidEnter() {
    console.log('ionViewDidEnter VideoclubPage');
  }

  ionViewWillLeave() {
    console.log('ionViewWillLeave VideoclubPage');
  }

  ionViewDidLeave() {
    console.log('ionViewDidLeave VideoclubPage');
  }
}
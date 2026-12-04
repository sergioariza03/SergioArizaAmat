import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { IonContent, IonHeader, IonTitle, IonToolbar, IonCard, IonCardHeader, IonCardTitle, IonCardContent, IonItem, IonIcon, IonLabel, IonButtons, IonBackButton, IonButton} from '@ionic/angular';
import { addIcons } from 'ionicons';
import { RouterLink } from '@angular/router';
import { book, mail, logoLinkedin, call } from 'ionicons/icons';

@Component({
  selector: 'app-autor',
  templateUrl: './autor.page.html',
  styleUrls: ['./autor.page.scss'],
  imports: [RouterLink, IonContent, IonHeader, IonTitle, IonToolbar, IonCard, IonCardHeader, IonCardTitle, IonCardContent, IonItem, IonIcon, IonLabel, IonButtons, IonBackButton, IonButton],
})
export class AutorPage implements OnInit {
  autor: {
    name: string;
    email: string;
    linkedin: string;
    phone: string;
  };

  constructor() {
    addIcons({ book, mail, logoLinkedin, call });

    this.autor = {
      name: 'Sergio Ariza Amat',
      email: 'saa64@alu.ua.es',
      linkedin: 'sergio-ariza-amat',
      phone: '620202020'
    };
  }

  ngOnInit() {}

  ionViewWillEnter() {
  console.log('ionViewWillEnter AutorPage');
  }

  ionViewDidEnter() {
    console.log('ionViewDidEnter AutorPage');
  }

  ionViewWillLeave() {
    console.log('ionViewWillLeave AutorPage');
  }

  ionViewDidLeave() {
    console.log('ionViewDidLeave AutorPage');
  }
}

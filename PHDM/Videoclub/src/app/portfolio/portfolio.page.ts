import { Component } from '@angular/core';

import { IonHeader, IonToolbar, IonTitle, IonContent, IonList, IonItem, IonLabel, IonButtons, IonBackButton} from '@ionic/angular';

@Component({
  selector: 'app-portfolio',
  templateUrl: './portfolio.page.html',
  styleUrls: ['./portfolio.page.scss'],
  standalone: true,
  imports: [IonHeader, IonToolbar, IonTitle, IonContent, IonList, IonItem, IonLabel, IonButtons, IonBackButton]
})
export class PortfolioPage {

  ionViewWillEnter() {
  console.log('ionViewWillEnter PortfolioPage');
  }

  ionViewDidEnter() {
    console.log('ionViewDidEnter PortfolioPage');
  }

  ionViewWillLeave() {
    console.log('ionViewWillLeave PortfolioPage');
  }

  ionViewDidLeave() {
    console.log('ionViewDidLeave PortfolioPage');
  }
}

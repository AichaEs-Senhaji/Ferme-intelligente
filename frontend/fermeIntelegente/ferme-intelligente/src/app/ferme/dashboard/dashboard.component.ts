import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FermeService } from '../../core/services/ferme.service';
import { AuthService } from '../../core/services/auth.service';

export interface MesureHistorique {
  date: string;
  zone?: string;
  temperature: number | string;
  humidite: number | string;
  luminosite: number | string;
  son: number | string;
}

export interface AlerteItem {
  icone?: string;
  titre: string;
  message: string;
  niveau?: 'ok' | 'warn';
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  private fermeService = inject(FermeService);
  private authService = inject(AuthService);
  private router = inject(Router);

  deviceId = 'NODE-01';

  temperature: number | string = 34.3;
  humidite: number | string = 52;
  luminosite: number | string = 705;
  niveauSonore: number | string = 63.4;

  irrigationActif = false;
  eclairageActif = false;
  ventilationActif = false;

  alertes: AlerteItem[] = [
    { icone: '🌡️', titre: 'Température', message: 'Température normale', niveau: 'ok' },
    { icone: '💧', titre: 'Humidité du sol', message: 'Humidité normale', niveau: 'ok' },
    { icone: '☀️', titre: 'Luminosité', message: 'Luminosité normale', niveau: 'ok' },
    { icone: '🔊', titre: 'Niveau sonore', message: 'Niveau sonore normal', niveau: 'ok' }
  ];

  historique: MesureHistorique[] = [];

  formMesure = {
    zone: 'ZONE-1',
    temperature: 28,
    humidite: 25,
    luminosite: 120,
    son: 55
  };

  ngOnInit(): void {
    this.chargerDonnees();
  }

  private formaterDate(val: any): string {
    if (!val) {
      return new Date().toLocaleString('fr-FR');
    }
    if (typeof val === 'string') {
      return val;
    }
    if (val.seconds) {
      return new Date(val.seconds * 1000).toLocaleString('fr-FR');
    }
    if (val._seconds) {
      return new Date(val._seconds * 1000).toLocaleString('fr-FR');
    }
    return new Date(val).toLocaleString('fr-FR');
  }

  chargerDonnees(): void {
    this.fermeService.getMesures(20).subscribe({
      next: (liste) => {
        if (!Array.isArray(liste) || liste.length === 0) {
          return;
        }

        let derniere = liste[0];
        this.temperature = derniere.temperature ?? derniere.temp ?? this.temperature;
        this.humidite = derniere.humidite ?? derniere.humiditeSol ?? this.humidite;
        this.luminosite = derniere.luminosite ?? derniere.lux ?? this.luminosite;
        this.niveauSonore =
          derniere.son ?? derniere.niveauSonore ?? derniere.bruit ?? this.niveauSonore;

        this.historique = liste.map((m: any) => ({
          date: this.formaterDate(m.date || m.timestamp || m.createdAt),
          zone: m.zone || 'ZONE-1',
          temperature: m.temperature ?? m.temp ?? '-',
          humidite: m.humidite ?? m.humiditeSol ?? '-',
          luminosite: m.luminosite ?? m.lux ?? '-',
          son: m.son ?? m.niveauSonore ?? m.bruit ?? '-'
        }));
      },
      error: (err) => {
        console.error('Erreur chargement mesures :', err);
      }
    });

    this.fermeService.getEtat(this.deviceId).subscribe({
      next: (etat) => {
        if (!etat) {
          return;
        }
        this.irrigationActif = Boolean(etat.irrigationActive ?? etat.irrigation);
        this.eclairageActif = Boolean(etat.eclairageActif ?? etat.eclairage);
        this.ventilationActif = Boolean(etat.ventilationActive ?? etat.ventilation);

        if (etat.temperature !== null && etat.temperature !== undefined) {
          this.temperature = etat.temperature;
        }
        if (etat.humiditeSol !== null && etat.humiditeSol !== undefined) {
          this.humidite = etat.humiditeSol;
        }
        if (etat.luminosite !== null && etat.luminosite !== undefined) {
          this.luminosite = etat.luminosite;
        }
        if (etat.son !== null && etat.son !== undefined) {
          this.niveauSonore = etat.son;
        }
      },
      error: () => {}
    });

    this.fermeService.getAlertes(10).subscribe({
      next: (listeAlertes) => {
        if (Array.isArray(listeAlertes) && listeAlertes.length > 0) {
          this.alertes = listeAlertes.map((a: any) => ({
            icone: a.icone || '⚠️',
            titre: a.titre || a.type || 'Alerte',
            message: a.message || a.description || 'Alerte active',
            niveau: a.niveau || 'warn'
          }));
        }
      },
      error: () => {}
    });
  }

  envoyerMesure(): void {
    let payload = {
      deviceId: this.deviceId,
      zone: this.formMesure.zone,
      temperature: Number(this.formMesure.temperature),
      humidite: Number(this.formMesure.humidite),
      humiditeSol: Number(this.formMesure.humidite),
      luminosite: Number(this.formMesure.luminosite),
      son: Number(this.formMesure.son)
    };

    this.fermeService.envoyerMesure(payload).subscribe({
      next: (res) => {
        this.temperature = res?.temperature ?? payload.temperature;
        this.humidite = res?.humidite ?? res?.humiditeSol ?? payload.humidite;
        this.luminosite = res?.luminosite ?? payload.luminosite;
        this.niveauSonore = res?.son ?? payload.son;

        this.historique = [
          {
            date: new Date().toLocaleString('fr-FR'),
            zone: payload.zone,
            temperature: this.temperature,
            humidite: this.humidite,
            luminosite: this.luminosite,
            son: this.niveauSonore
          },
          ...this.historique
        ];

        this.chargerDonnees();
      },
      error: (err) => {
        console.error('Erreur envoi mesure :', err);
      }
    });
  }

  toggleIrrigation(): void {
    this.irrigationActif = !this.irrigationActif;
    this.fermeService
      .modifierActionneurs(this.deviceId, { irrigationActive: this.irrigationActif })
      .subscribe({ error: (err) => console.error('Erreur irrigation :', err) });
  }

  toggleEclairage(): void {
    this.eclairageActif = !this.eclairageActif;
    this.fermeService
      .modifierActionneurs(this.deviceId, { eclairageActif: this.eclairageActif })
      .subscribe({ error: (err) => console.error('Erreur éclairage :', err) });
  }

  toggleVentilation(): void {
    this.ventilationActif = !this.ventilationActif;
    this.fermeService
      .modifierActionneurs(this.deviceId, { ventilationActive: this.ventilationActif })
      .subscribe({ error: (err) => console.error('Erreur ventilation :', err) });
  }

  chargerXml(): void {
    this.fermeService.exporterXml(this.deviceId).subscribe({
      next: (blob) => {
        this.declencherTelechargement(blob, `ferme-${this.deviceId}.xml`);
      },
      error: (err) => {
        console.error('Erreur export XML :', err);
      }
    });
  }

  telechargerXml(): void {
    this.chargerXml();
  }

  telechargerXsd(): void {
    this.fermeService.telechargerXsd().subscribe({
      next: (blob) => {
        this.declencherTelechargement(blob, 'ferme.xsd');
      },
      error: (err) => {
        console.error('Erreur téléchargement XSD :', err);
      }
    });
  }

  private declencherTelechargement(blob: Blob, nomFichier: string): void {
    let url = window.URL.createObjectURL(blob);
    let lien = document.createElement('a');
    lien.href = url;
    lien.download = nomFichier;
    lien.click();
    window.URL.revokeObjectURL(url);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
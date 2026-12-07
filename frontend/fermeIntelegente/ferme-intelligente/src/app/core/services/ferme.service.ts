import { Injectable, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MesureFerme {
  deviceId: string;
  zone: string;
  temperature: number;
  humidite: number;
  humiditeSol?: number;
  luminosite: number;
  son: number;
}

@Injectable({
  providedIn: 'root'
})
export class FermeService {
  private http = inject(HttpClient);
  private platformId = inject(PLATFORM_ID);

  private getApiUrl(): string {
    let host = isPlatformBrowser(this.platformId) ? window.location.hostname : 'localhost';
    return `http://${host}:3000/api/ferme`;
  }

  envoyerMesure(payload: MesureFerme): Observable<any> {
    let body = {
      ...payload,
      humiditeSol: payload.humiditeSol ?? payload.humidite
    };
    return this.http.post(`${this.getApiUrl()}/mesures`, body);
  }

  getMesures(limit = 20): Observable<any[]> {
    return this.http.get<any[]>(`${this.getApiUrl()}/mesures?limit=${limit}`);
  }

  getEtat(deviceId = 'NODE-01'): Observable<any> {
    return this.http.get<any>(`${this.getApiUrl()}/etats/${deviceId}`);
  }

  modifierActionneurs(
    deviceId: string,
    updates: {
      irrigationActive?: boolean;
      eclairageActif?: boolean;
      ventilationActive?: boolean;
    }
  ): Observable<any> {
    return this.http.patch(`${this.getApiUrl()}/etats/${deviceId}`, updates);
  }

  getAlertes(limit = 20): Observable<any[]> {
    return this.http.get<any[]>(`${this.getApiUrl()}/alertes?limit=${limit}`);
  }

  exporterXml(deviceId = 'NODE-01'): Observable<Blob> {
    return this.http.get(`${this.getApiUrl()}/export-xml/${deviceId}`, {
      responseType: 'blob'
    });
  }

  telechargerXsd(): Observable<Blob> {
    return this.http.get(`${this.getApiUrl()}/xsd`, {
      responseType: 'blob'
    });
  }

  importerXml(xmlContent: string): Observable<any> {
    let headers = new HttpHeaders({ 'Content-Type': 'application/xml' });
    return this.http.post(`${this.getApiUrl()}/import-xml`, xmlContent, { headers });
  }
}
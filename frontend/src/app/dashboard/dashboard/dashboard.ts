
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { jsPDF } from 'jspdf';
import { switchMap } from 'rxjs/operators';
import { of } from 'rxjs';

import { ActivityService, ActivityHistory, ActivityRequest } from '../../services/activity';
import { SidebarComponent } from '../sidebar/sidebar';
import { CarbonChartComponent } from '../carbon-chart/carbon-chart';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent, CarbonChartComponent],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class DashboardComponent implements OnInit {

  greeting = '';
  currentTimeZone = '';

  formData: ActivityRequest = {
    userName: '',
    electricityUnits: 0,
    vehicleType: 'CAR',
    distanceTravelled: 100,
    foodType: 'NONVEG'
  };

  carbonScore = 0;
  carbonEmission = 0;
  treesSaved = 0;
  goalPercentage = 0;
  ecoLevel = 'Beginner';
  recommendation = '';
  isLoading = false;
  errorMessage = '';
  history: ActivityHistory[] = [];

  constructor(
    private service: ActivityService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentTimeZone = Intl.DateTimeFormat().resolvedOptions().timeZone;
    const currentHour = new Date().getHours();

    if (currentHour < 12)       this.greeting = 'Good Morning';
    else if (currentHour < 17)  this.greeting = 'Good Afternoon';
    else if (currentHour < 21)  this.greeting = 'Good Evening';
    else                        this.greeting = 'Good Night';

    const user = localStorage.getItem('user');
    if (!user) {
      this.router.navigate(['/login']);
      return;
    }

    const userName = localStorage.getItem('userName');
    if (userName) {
      this.formData.userName = userName;
      this.loadHistory();
    }
  }

  loadHistory(): void {
    if (!this.formData.userName) return;

    this.service.getHistory(this.formData.userName).subscribe({
      next: (data) => {
        this.history = data || [];
        this.cdr.detectChanges();
      },
      error: (err) => console.error('History failed:', err)
    });
  }

  calculate(): void {
    this.errorMessage = '';
    this.recommendation = '';
    this.isLoading = true;

    // Fixed: replaced nested subscribe() anti-pattern with switchMap
    // Flow: saveActivity → parallel (getRecommendation + loadHistory)
    this.service.saveActivity(this.formData).pipe(
      switchMap(result => {
        // Update score and emission from saved activity
        this.carbonScore    = Number(result?.carbonScore) || 0;
        this.carbonEmission = Number(result?.carbonEmission) || 0;
        this.treesSaved     = Math.max(1, Math.round(this.carbonScore / 10));
        this.goalPercentage = Math.min(this.carbonScore, 100);
        this.ecoLevel       = this.getEcoLevel();

        // Reload history in background (don't block recommendation)
        this.loadHistory();

        // Chain to AI recommendation call
        return this.service.getRecommendation(this.formData);
      })
    ).subscribe({
      next: (aiResult) => {
        this.recommendation = aiResult?.recommendation || 'No tips available.';
        localStorage.setItem('recommendation', this.recommendation);
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        // If recommendation fails after save, show partial result
        if (this.carbonScore > 0) {
          this.recommendation = 'AI recommendation is currently unavailable.';
        } else {
          this.errorMessage = 'Unable to process request. Please check your connection.';
        }
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  getEcoLevel(): string {
    if (this.carbonScore >= 90) return '🏆 Eco Champion';
    if (this.carbonScore >= 75) return '🌿 Green User';
    if (this.carbonScore >= 50) return '📘 Eco Learner';
    return '🌱 Beginner';
  }

  downloadReport(): void {
    const doc = new jsPDF();
    doc.setFontSize(18);
    doc.text('EcoTrackAI Carbon Report', 10, 20);
    doc.setFontSize(12);
    doc.text(`User: ${this.formData.userName}`, 10, 35);
    doc.text(`Carbon Score: ${this.carbonScore} / 100`, 10, 45);
    doc.text(`CO2 Emission: ${this.carbonEmission} kg`, 10, 55);
    doc.text(`Eco Level: ${this.ecoLevel}`, 10, 65);
    doc.text(`Trees Saved Equivalent: ${this.treesSaved}`, 10, 75);
    if (this.recommendation) {
      doc.setFontSize(10);
      const lines = doc.splitTextToSize(`Recommendation:\n${this.recommendation}`, 180);
      doc.text(lines, 10, 90);
    }
    doc.save(`EcoTrackAI_Report_${this.formData.userName}.pdf`);
  }

  logout(): void {
    localStorage.clear();
    this.router.navigate(['/login']);
  }
}
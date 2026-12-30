import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './profile.html',
  styleUrls: ['./profile.css']
})
export class ProfileComponent implements OnInit {

  user: any = {};

  constructor(
    private router: Router
  ) {}

  ngOnInit(): void {

    const storedUser =
      localStorage.getItem('user');

    if (storedUser) {

      this.user =
        JSON.parse(storedUser);
    }
  }

  logout(): void {

    localStorage.clear();

    this.router.navigate(
      ['/login']
    );
  }

  goToDashboard(): void {

    this.router.navigate(
      ['/dashboard']
    );
  }
}
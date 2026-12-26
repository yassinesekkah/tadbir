import { Component } from '@angular/core';
import { MessageModule } from 'primeng/message';

@Component({
  selector: 'app-home',
  imports: [MessageModule],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {}

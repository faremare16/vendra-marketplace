import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ListingSummaryResponse } from '../../models/listing.model';

@Component({
  imports: [RouterLink, CurrencyPipe, CommonModule],
  selector: 'app-listing-card',
  styleUrl: './listing-card.css',
  templateUrl: './listing-card.html',
})
export class ListingCard {
  listing=input.required<ListingSummaryResponse>();
}

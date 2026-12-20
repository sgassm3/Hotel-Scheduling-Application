import { Component, OnInit } from '@angular/core';
import {FormControl, FormGroup, Validators} from '@angular/forms';
import {HttpClient, HttpErrorResponse} from "@angular/common/http";
import { Observable } from 'rxjs';





@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {

  constructor(private httpClient: HttpClient) {
  }

  private baseURL: string = 'http://localhost:8080';

  private getUrl: string = this.baseURL + '/room/reservation/v1/';
  private postUrl: string = this.baseURL + '/room/reservation/v1';
  public submitted!: boolean;
  roomsearch!: FormGroup;
  rooms: Room[] | undefined;
  request!: ReserveRoomRequest;
  currentCheckInVal!: string;
  currentCheckOutVal!: string;
  welcomeMessageEn: string = '';
  welcomeMessageFr: string = '';
  timesConvert: string = '';
  searchMessage: string = '';
  searchError: boolean = false;
  searchPending: boolean = false;
  recommendedDates: DateRangeRecommendation | undefined;
  recommendationMessage: string = '';
  recommendationPending: boolean = false;
  reservationMessage: string = '';
  reservationError: boolean = false;
  reservationPending: boolean = false;

  ngOnInit() {
    this.roomsearch = new FormGroup({
      checkin: new FormControl('', Validators.required),
      checkout: new FormControl('', Validators.required)
    });

    this.fetchWelcomeMessageEn();
    this.fetchWelcomeMessageFr();
    this.fetchTimezoneConversion();


    //     this.rooms=ROOMS;


    const roomsearchValueChanges$ = this.roomsearch.valueChanges;

    // subscribe to the stream
    roomsearchValueChanges$.subscribe(x => {
      this.currentCheckInVal = x.checkin;
      this.currentCheckOutVal = x.checkout;
    });
  }


  onSubmit({value, valid}: { value: Roomsearch, valid: boolean }) {
    this.searchMessage = '';
    this.searchError = false;
    this.reservationMessage = '';
    this.recommendedDates = undefined;
    this.recommendationMessage = '';
    this.recommendationPending = false;
    this.rooms = undefined;

    if (!valid || !value.checkin || !value.checkout) {
      this.searchError = true;
      this.searchMessage = 'Choose both check-in and check-out dates to search for rooms.';
      return;
    }

    if (value.checkout <= value.checkin) {
      this.searchError = true;
      this.searchMessage = 'Check-out date must be after check-in date.';
      return;
    }

    this.currentCheckInVal = value.checkin;
    this.currentCheckOutVal = value.checkout;
    this.searchPending = true;
    this.rooms = undefined;

    this.getAll().subscribe({
      next: response => {
        this.rooms = response.content;
        this.rooms.forEach(room => {
          room.priceEuro = room.price;
          room.priceCAD = room.price;
        });
        this.searchPending = false;
        if (this.rooms.length === 0) {
          this.searchMessage = 'No rooms are available for those dates.';
          this.findRecommendedDates(value.checkin, value.checkout);
        }
      },
      error: (error: HttpErrorResponse) => {
        this.rooms = undefined;
        this.searchPending = false;
        this.searchError = true;
        this.searchMessage = error.status === 400
          ? 'Check your dates and try the search again.'
          : 'Room availability could not be loaded. Please try again.';
      }
    });
  }

  findRecommendedDates(checkin: string, checkout: string) {
    this.recommendationPending = true;
    this.httpClient.get<DateRangeRecommendation>(this.baseURL + '/room/reservation/v1/recommended-dates', {
      params: {checkin: checkin, checkout: checkout}
    }).subscribe({
      next: recommendation => {
        this.recommendedDates = recommendation;
        this.recommendationPending = false;
      },
      error: (error: HttpErrorResponse) => {
        this.recommendationPending = false;
        this.recommendationMessage = error.status === 404
          ? 'No available dates were found within the next year.'
          : 'Could not find recommended dates right now.';
      }
    });
  }

  useRecommendedDates() {
    if (!this.recommendedDates) {
      return;
    }

    this.roomsearch.patchValue({
      checkin: this.recommendedDates.checkin,
      checkout: this.recommendedDates.checkout
    });
    this.onSubmit({value: this.roomsearch.value, valid: this.roomsearch.valid});
  }

  reserveRoom(room: Room) {
    if (this.reservationPending) {
      return;
    }

    this.reservationError = false;
    this.reservationMessage = '';
    if (!this.currentCheckInVal || !this.currentCheckOutVal ||
        this.currentCheckInVal.trim() === '' || this.currentCheckOutVal.trim() === '') {
      this.reservationError = true;
      this.reservationMessage = 'Choose check-in and check-out dates before reserving a room.';
      return;
    }

    this.request = new ReserveRoomRequest(String(room.id), this.currentCheckInVal, this.currentCheckOutVal);
    this.createReservation(this.request, room);
  }

  createReservation(body: ReserveRoomRequest, room: Room) {
    this.reservationPending = true;
    this.reservationMessage = 'Submitting your reservation...';

    this.httpClient.post<{id: number}>(this.postUrl, body)
      .subscribe({
        next: reservation => {
          this.reservationPending = false;
          this.reservationError = false;
          this.reservationMessage = 'Reservation confirmed for Room #' + room.roomNumber +
            '. Confirmation #' + reservation.id + '.';
          this.rooms = (this.rooms || [])
            .filter(availableRoom => String(availableRoom.id) !== String(body.roomId));
        },
        error: (error: HttpErrorResponse) => {
          this.reservationPending = false;
          this.reservationError = true;
          if (error.status === 409) {
            this.reservationMessage = 'That room was just reserved for those dates. Search again to refresh availability.';
          } else if (error.status === 400) {
            this.reservationMessage = 'Check your dates and try the reservation again.';
          } else if (error.status === 404) {
            this.reservationMessage = 'That room could not be found. Search again to refresh availability.';
          } else {
            this.reservationMessage = 'The reservation could not be completed. Please try again.';
          }
        }
      });
  }

  /*mapRoom(response:HttpResponse<any>): Room[]{
    return response.body;
  }*/

  getAll(): Observable<{content: Room[]}> {
    return this.httpClient.get<{content: Room[]}>(this.baseURL + '/room/reservation/v1', {
      params: {
        checkin: this.currentCheckInVal,
        checkout: this.currentCheckOutVal
      }
    });
  }


  fetchWelcomeMessageEn() {
    this.httpClient.get('http://localhost:8080/api/welcome-messageEn', { responseType: 'text' })
      .subscribe(
        (welcomeMsgEn: string) => {
          this.welcomeMessageEn = welcomeMsgEn;
      },
      (error) => {
        console.error('OOPS ERROR FETChING ENGLISH WELCOME MESSAGE', error);

      }
    );
  }

  fetchWelcomeMessageFr() {
    this.httpClient.get('http://localhost:8080/api/welcome-messageFr', { responseType: 'text' })
      .subscribe(
        (welcomeMsgFr: string) => {
          this.welcomeMessageFr = welcomeMsgFr;
      },
      (error) => {
        console.error('OOPS ERROR FETChING FRENCH WELCOME MESSAGE', error);

      }
    );
  }

  fetchTimezoneConversion() {
    this.httpClient.get('http://localhost:8080/api/Timezone', { responseType: 'text' })
      .subscribe(
        (times: string) => {
          this.timesConvert = times;
        },
        (error) => {
          console.error('OOPS ERROR FETChING TIMEZONE CONVERSION', error);

        }
      );
  }
}



export interface Roomsearch{
    checkin:string;
    checkout:string;
  }

export interface DateRangeRecommendation {
  checkin: string;
  checkout: string;
}




export interface Room{
  id:string;
  roomNumber:string;
  price:string;
  priceEuro:string;
  priceCAD:string;
  links:string;

}
export class ReserveRoomRequest {
  roomId:string;
  checkin:string;
  checkout:string;

  constructor(roomId:string,
              checkin:string,
              checkout:string) {

    this.roomId = roomId;
    this.checkin = checkin;
    this.checkout = checkout;
  }


}

/*
var ROOMS: Room[]=[
  {
  "id": "13932123",
  "roomNumber" : "409",
  "price" :"20",
  "links" : ""
},
{
  "id": "139324444",
  "roomNumber" : "509",
  "price" :"30",
  "links" : ""
},
{
  "id": "139324888",
  "roomNumber" : "609",
  "price" :"40",
  "links" : ""
}
] */


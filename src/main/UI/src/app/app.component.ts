import { Component, OnInit } from '@angular/core';
import {FormControl, FormGroup} from '@angular/forms';
import {HttpClient, HttpResponse,HttpHeaders} from "@angular/common/http";
import { Observable } from 'rxjs';
import {map} from "rxjs/operators";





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
  rooms!: Room[];
  request!: ReserveRoomRequest;
  currentCheckInVal!: string;
  currentCheckOutVal!: string;
  welcomeMessageEn: string = '';
  welcomeMessageFr: string = '';
  timesConvert: string = '';

  ngOnInit() {
    this.roomsearch = new FormGroup({
      checkin: new FormControl(' '),
      checkout: new FormControl(' ')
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
    this.getAll().subscribe(
      rooms => {
        console.log(Object.values(rooms)[0]);
        this.rooms = <Room[]>Object.values(rooms)[0];
        this.rooms.forEach( room => {room.priceEuro = room.price; room.priceCAD = room.price;})
      }
    );
  }

  reserveRoom(value: string) {
    this.request = new ReserveRoomRequest(value, this.currentCheckInVal, this.currentCheckOutVal);

    this.createReservation(this.request);
  }

  createReservation(body: ReserveRoomRequest) {
    let bodyString = JSON.stringify(body); // Stringify payload
    let headers = new Headers({'Content-Type': 'application/json'}); // ... Set content type to JSON
    // let options = new RequestOptions({headers: headers}); // Create a request option

    const options = {
      headers: new HttpHeaders().append('key', 'value'),

    }

    this.httpClient.post(this.postUrl, body, options)
      .subscribe(res => console.log(res));
  }

  /*mapRoom(response:HttpResponse<any>): Room[]{
    return response.body;
  }*/

  getAll(): Observable<any> {


    return this.httpClient.get(this.baseURL + '/room/reservation/v1?checkin=' + this.currentCheckInVal + '&checkout=' + this.currentCheckOutVal, {responseType: 'json'});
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


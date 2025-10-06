import { BrowserModule } from '@angular/platform-browser';
import { NgModule } from '@angular/core';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

import { AdminViewMaterialComponent } from './components/admin-view-material/admin-view-material.component';
import { AdminviewfeedbackComponent } from './components/adminviewfeedback/adminviewfeedback.component';
import { ErrorComponent } from './components/error/error.component';
import { HomePageComponent } from './components/home-page/home-page.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { UseraddfeedbackComponent } from './components/useraddfeedback/useraddfeedback.component';
import { UseraddrequestComponent } from './components/useraddrequest/useraddrequest.component';
import { UsernavComponent } from './components/usernav/usernav.component';
import { UserviewappliedrequestComponent } from './components/userviewappliedrequest/userviewappliedrequest.component';
import { UserviewfeedbackComponent } from './components/userviewfeedback/userviewfeedback.component';
import { UserviewmaterialComponent } from './components/userviewmaterial/userviewmaterial.component';
import {HTTP_INTERCEPTORS, HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import { AdminnavComponent } from './components/adminnav/adminnav.component';
import { AdminMaterialComponent } from './components/admin-material/admin-material.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AdminviewappliedrequestComponent } from './components/adminviewappliedrequest/adminviewappliedrequest.component';
import { AdminInsightsComponent } from './components/admin-insights/admin-insights.component';
import { JwtInterceptor } from './interceptors/jwt.interceptor';
import { MainmaterialsComponent } from './components/mainmaterials/mainmaterials.component';
import { MainfeedbacksComponent } from './components/mainfeedbacks/mainfeedbacks.component';
import { MainnavComponent } from './components/mainnav/mainnav.component';
import { OtpComponent } from './components/otp/otp.component';
import { LoaderComponent } from './loader/loader/loader.component';



@NgModule({
  declarations: [
    AppComponent,
    AdminViewMaterialComponent,
    AdminviewfeedbackComponent,
    AdminnavComponent,
    ErrorComponent,
    HomePageComponent,
    LoginComponent,
    SignupComponent,
    UseraddfeedbackComponent,
    UseraddrequestComponent,
    UsernavComponent,
    UserviewappliedrequestComponent,
    UserviewfeedbackComponent,
    UserviewmaterialComponent,
    AdminMaterialComponent,
    AdminviewappliedrequestComponent,
    AdminInsightsComponent,
    MainnavComponent,
    MainmaterialsComponent,
    MainfeedbacksComponent,
    OtpComponent,
    LoaderComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    ReactiveFormsModule,
    FormsModule,
    ToastrModule.forRoot({  
      positionClass: 'toast-top-right',
      timeOut: 3000,
      closeButton: true,
      progressBar: true,
      preventDuplicates: true
    })
  ],
  providers: [{
    provide : HTTP_INTERCEPTORS,
    useClass : JwtInterceptor,
    multi : true
  }],
  bootstrap: [AppComponent]
})
export class AppModule { }


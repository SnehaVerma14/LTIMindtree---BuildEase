import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { HomePageComponent } from './components/home-page/home-page.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { UsernavComponent } from './components/usernav/usernav.component';
import { UserviewmaterialComponent } from './components/userviewmaterial/userviewmaterial.component';
import { UseraddrequestComponent } from './components/useraddrequest/useraddrequest.component';
import { UserviewappliedrequestComponent } from './components/userviewappliedrequest/userviewappliedrequest.component';
import { UseraddfeedbackComponent } from './components/useraddfeedback/useraddfeedback.component';
import { UserviewfeedbackComponent } from './components/userviewfeedback/userviewfeedback.component';
import { AdminnavComponent } from './components/adminnav/adminnav.component';
import { AdminMaterialComponent } from './components/admin-material/admin-material.component';
import { AdminViewMaterialComponent } from './components/admin-view-material/admin-view-material.component';
import { AdminviewappliedrequestComponent } from './components/adminviewappliedrequest/adminviewappliedrequest.component';
import { AdminviewfeedbackComponent } from './components/adminviewfeedback/adminviewfeedback.component';
import { AdminInsightsComponent } from './components/admin-insights/admin-insights.component';
import { ErrorComponent } from './components/error/error.component';
import { UserGuard } from './guard/user.guard';
import { AdminGuard } from './guard/admin.guard';
import { MainfeedbacksComponent } from './components/mainfeedbacks/mainfeedbacks.component';
import { MainmaterialsComponent } from './components/mainmaterials/mainmaterials.component';
import { OtpComponent } from './components/otp/otp.component';

const routes: Routes = [
  {path:'',redirectTo:'home',pathMatch:'full'},
  {path: "home", component:HomePageComponent},
  {path:"login", component:LoginComponent},
  {path:"signup", component:SignupComponent},
  {path:"otp",component:OtpComponent},

  {path:'allmaterials',component:MainmaterialsComponent},
  {path:'allfeedbacks',component:MainfeedbacksComponent},

  //User Routes {Protected}
  {
    path:'user', component: UsernavComponent, 
    canActivate:[UserGuard], 
    children:[
      {path: "home", component:HomePageComponent},
      {path:'materials', component:UserviewmaterialComponent},
      {path:'add-requests/:id', component:UseraddrequestComponent},
      {path:'requests', component:UserviewappliedrequestComponent},
      {path:'add-feedback/:id', component:UseraddfeedbackComponent},
      {path:'feedbacks', component:UserviewfeedbackComponent},
      {path:'', redirectTo:'materials', pathMatch:'full'}
    ]
  },
  // Admin Routes {Protected}
  {
    path:'admin', component: AdminnavComponent, 
    canActivate:[AdminGuard],
    children:[
      {path: "home", component:HomePageComponent},
      {path:'insights', component:AdminInsightsComponent},
      {path:'material', component:AdminMaterialComponent},
      {path:'material/:id', component:AdminMaterialComponent},
      {path:'materials', component:AdminViewMaterialComponent},
      {path:'requests', component:AdminviewappliedrequestComponent},
      {path:'feedbacks', component:AdminviewfeedbackComponent},
      {path:'', redirectTo:'materials', pathMatch:'full'}
    ]
  },

  // Error Page
  {path:'**', component:ErrorComponent},

  // Wildcard route
  // {path:'**', redirectTo:'/home'}

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
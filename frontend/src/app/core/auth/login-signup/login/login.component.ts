import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { Router } from '@angular/router';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  username = '';
  password = '';
  errorMessage = '';
currentYear = new Date().getFullYear();

  constructor(private authService: AuthService, private userService: UserService, private router: Router) {}

  onLogin() {
    this.errorMessage = '';
    this.authService.login(this.username, this.password).subscribe({
      next: (res) => {
        // save token and username for later use
        this.authService.saveToken(res.token, res.tokenType);
        this.authService.saveUsername(this.username);
        // console.log('Login response:', res);

        // fetch user id by username and store it
        this.userService.getUsersByName(this.username).subscribe({
          next: (users) => {
            if (Array.isArray(users) && users.length > 0) {
              const user = users[0];
              const id = Number(user.userId || user.id || user.userID || user.id);
              this.authService.saveUserId(id);
              // console.log('Saved userId', id);
            }
            // navigate to dashboard regardless
            // alert("login successful")
            this.router.navigate(['/dashboard']);
          },
          error: () => {
            // If lookup fails, try to extract username from token and save it
            const unameFromToken = this.authService.getUsernameFromToken();
            if (unameFromToken) {
              this.authService.saveUsername(unameFromToken);
              // try a lookup with that username
              this.userService.getUsersByName(unameFromToken).subscribe({
                next: (users2) => {
                  if (Array.isArray(users2) && users2.length > 0) {
                    const user = users2[0];
                    const id = Number(user.userId || user.id || user.userID || user.id);
                    this.authService.saveUserId(id);
                    // console.log('Saved userId from token lookup', id);
                  }
                  this.router.navigate(['/dashboard']);
                },
                error: () => {
                  this.router.navigate(['/dashboard']);
                }
              });
            } else {
              // proceed to dashboard even if we couldn't fetch user
              this.router.navigate(['/dashboard']);
            }
          }
        });

      },
      error: (err) => {
        console.error('Login error', err);
        this.errorMessage = err?.error?.message || 'Invalid credentials';
      }
    });
  }

  // onregister (){
    
  // }
}

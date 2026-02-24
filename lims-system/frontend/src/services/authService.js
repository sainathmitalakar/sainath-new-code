import { jwtDecode } from 'jwt-decode';

const TOKEN_KEY = 'lims_token';
const USER_KEY = 'lims_user';

class AuthService {
  getToken() {
    return localStorage.getItem(TOKEN_KEY);
  }

  setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
  }

  removeToken() {
    localStorage.removeItem(TOKEN_KEY);
  }

  getUser() {
    const userStr = localStorage.getItem(USER_KEY);
    if (userStr) {
      try {
        return JSON.parse(userStr);
      } catch (error) {
        return null;
      }
    }
    return null;
  }

  setUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user));
  }

  removeUser() {
    localStorage.removeItem(USER_KEY);
  }

  isAuthenticated() {
    const token = this.getToken();
    if (!token) return false;

    try {
      const decoded = jwtDecode(token);
      const currentTime = Date.now() / 1000;

      if (decoded.exp < currentTime) {
        this.logout();
        return false;
      }

      return true;
    } catch (error) {
      this.logout();
      return false;
    }
  }

  getUserRole() {
    const user = this.getUser();
    return user?.role || null;
  }

  hasRole(requiredRole) {
    const userRole = this.getUserRole();
    if (!userRole) return false;

    // Role hierarchy: admin > lab_tech > receptionist
    const roleHierarchy = {
      'admin': 3,
      'lab_tech': 2,
      'receptionist': 1,
    };

    return roleHierarchy[userRole] >= roleHierarchy[requiredRole];
  }

  logout() {
    this.removeToken();
    this.removeUser();
  }

  login(token, user) {
    this.setToken(token);
    this.setUser(user);
  }
}

const authService = new AuthService();
export default authService;

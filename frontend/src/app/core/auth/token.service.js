angular.module('app')
  .service('TokenService', function() {
    var TOKEN_KEY = 'access_token';
    var REFRESH_KEY = 'refresh_token';
    var TOKEN_TYPE_KEY = 'token_type';
    var USER_KEY = 'current_user';

    this.getAccessToken = function() {
      return localStorage.getItem(TOKEN_KEY);
    };

    this.setAccessToken = function(token) {
      localStorage.setItem(TOKEN_KEY, token);
    };

    this.removeAccessToken = function() {
      localStorage.removeItem(TOKEN_KEY);
    };

    this.getRefreshToken = function() {
      return localStorage.getItem(REFRESH_KEY);
    };

    this.setRefreshToken = function(token) {
      localStorage.setItem(REFRESH_KEY, token);
    };

    this.removeRefreshToken = function() {
      localStorage.removeItem(REFRESH_KEY);
    };

    this.getTokenType = function() {
      return localStorage.getItem(TOKEN_TYPE_KEY) || 'Bearer';
    };

    this.setTokenType = function(type) {
      localStorage.setItem(TOKEN_TYPE_KEY, type);
    };

    this.getCurrentUser = function() {
      var userStr = localStorage.getItem(USER_KEY);
      if (userStr) {
        try {
          return JSON.parse(userStr);
        } catch(e) {
          return null;
        }
      }
      var token = this.getAccessToken();
      if (token) {
        var decoded = this.decodeToken(token);
        if (decoded) {
          this.setCurrentUser(decoded);
          return decoded;
        }
      }
      return null;
    };

    this.setCurrentUser = function(user) {
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    };

    this.clearAll = function() {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(REFRESH_KEY);
      localStorage.removeItem(TOKEN_TYPE_KEY);
      localStorage.removeItem(USER_KEY);
    };

    this.isAuthenticated = function() {
      var token = this.getAccessToken();
      if (!token) return false;
      var decoded = this.decodeToken(token);
      if (!decoded) return false;
      var now = Math.floor(Date.now() / 1000);
      return decoded.exp > now;
    };

    this.decodeToken = function(token) {
      try {
        var parts = token.split('.');
        if (parts.length !== 3) return null;
        var payload = parts[1];
        payload = payload.replace(/-/g, '+').replace(/_/g, '/');
        switch (payload.length % 4) {
          case 0: break;
          case 2: payload += '=='; break;
          case 3: payload += '='; break;
          default: return null;
        }
        var decoded = decodeURIComponent(escape(atob(payload)));
        return JSON.parse(decoded);
      } catch(e) {
        return null;
      }
    };
  });
